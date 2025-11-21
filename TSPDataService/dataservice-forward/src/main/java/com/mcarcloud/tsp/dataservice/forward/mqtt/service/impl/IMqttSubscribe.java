package com.mcarcloud.tsp.dataservice.forward.mqtt.service.impl;

//@Slf4j
//@Component
//public class IMqttSubscribe {
//
//	public static final String MQTT_RECEIVED_TOPIC = "mqtt_receivedTopic";
//
//	//@Resource
//	//private KafkaProducer kafkaProducer;
//
//	@Bean
//	@ServiceActivator(inputChannel = "mqttInboundChannel")
//	public MessageHandler mqttInbound() {
//		return message -> {
//			String topic = (String) message.getHeaders().get(MQTT_RECEIVED_TOPIC);
//			assert topic != null;
//			switch (topic) {
//				case "sink-demo":
//					String payload = (String) message.getPayload();
//					//将订阅的数据发送到 Kafka
//					//kafkaProducer.sendMessage(payload);
//					log.info(payload);
//					break;
//				default:
//					break;
//			}
//		};
//	}
//}
