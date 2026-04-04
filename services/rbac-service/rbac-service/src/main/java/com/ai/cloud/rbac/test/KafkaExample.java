/*
package com.ai.cloud.rbac.test;


*/
/**
 * Kafka Starter 使用示例
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-02 01:20
 *//*

   @Component
   public class KafkaExample {

       @Autowired
       private AiKafkaTemplate aiKafkaTemplate;

       @Autowired
       private KafkaEventBus kafkaEventBus;

       */
/** 示例：发送普通消息 *//*

                public void sendMessageExample() {
                    // 异步发送消息
                    aiKafkaTemplate.sendAsync("test-topic", "key1", "Hello Kafka!");

                    // 发送带有自定义头部的消息
                    java.util.Map<String, String> headers = new java.util.HashMap<>();
                    headers.put("custom-header", "value");
                    aiKafkaTemplate.sendAsync("test-topic", "key2", "Hello with headers!", headers);
                }

                */
/** 示例：使用事件总线发送领域事件 *//*

                          public void sendEventExample() {
                              // 假设我们有一个用户创建事件
                              // UserCreatedEvent event = new UserCreatedEvent();
                              // event.setEventId(java.util.UUID.randomUUID().toString());
                              // event.setUserId(1L);
                              // event.setUsername("testuser");
                              //
                              // kafkaEventBus.publish(event);
                          }
                      }*/
