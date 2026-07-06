package br.edu.utfpr.gerenciador;

import com.mongodb.client.ChangeStreamIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.model.changestream.ChangeStreamDocument;
import com.mongodb.client.model.changestream.OperationType;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

@Component
public class PedidoChangeStreamListener {

    private static final Logger logger = LoggerFactory.getLogger(PedidoChangeStreamListener.class);

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @PostConstruct
    public void iniciarChangeStream() {
        Thread thread = new Thread(() -> {
            MongoCollection<Document> collection = mongoTemplate.getCollection("pedidos");
            ChangeStreamIterable<Document> changeStream = collection.watch();

            try (MongoCursor<ChangeStreamDocument<Document>> cursor = changeStream.iterator()) {
                while (cursor.hasNext()) {
                    ChangeStreamDocument<Document> event = cursor.next();
                    if (event.getOperationType() == OperationType.INSERT) {
                        Document fullDocument = event.getFullDocument();
                        if (fullDocument != null) {
                            Map<String, Object> pedido = new HashMap<>();
                            pedido.put("pedidoId", fullDocument.getObjectId("_id").toString());

                            Object dados = fullDocument.get("dados");
                            if (dados instanceof Map<?, ?> dadosMap) {
                                dadosMap.forEach((k, v) -> pedido.put(k.toString(), v));
                            }

                            Map<String, Object> evento = new HashMap<>(pedido);
                            evento.put("tipoEvento", "confirmação-compra");

                            logger.info("Publicando confirmação de compra em fila.email");
                            rabbitTemplate.convertAndSend(RabbitMQConfig.FILA_EMAIL, evento);

                            rabbitTemplate.convertAndSend(RabbitMQConfig.FILA_PAGAMENTO, pedido);
                            logger.info("Pedido publicado na fila.pagamento");
                        }
                    }
                }
            }
        });

        thread.setDaemon(true);
        thread.setName("change-stream-pedidos");
        thread.start();
    }
}
