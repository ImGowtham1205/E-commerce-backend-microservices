package com.example.MailService.configuration;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.ByteArraySerializer;
import org.apache.kafka.common.serialization.LongSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaOperations;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaErrorHandlingConfig {
	
	private static final String SERVICE = "mail-service";
	
	@Bean
	DefaultErrorHandler errorHandling(@Value("${spring.kafka.bootstrap-servers}")List<String> servers) {
		
		Map<Class<?>,KafkaOperations<?,?>>templates = new LinkedHashMap<>();
		
		templates.put(byte[].class, template(servers, ByteArraySerializer.class));
		templates.put(Object.class, template(servers, JacksonJsonSerializer.class));
		
		DeadLetterPublishingRecoverer recover = new DeadLetterPublishingRecoverer(templates,
			(record,ex) -> new TopicPartition(record.topic()+ ":" + SERVICE + ".DLT", record.partition()));
		FixedBackOff backOff = new FixedBackOff(3000L, 3);
		return new DefaultErrorHandler(recover, backOff);
	}
	
	private KafkaTemplate<Long, Object> template(List<String> servers, Class<?> valueSerilizer){
		Map<String,Object> props = new HashMap<>();
		props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, servers);
		props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, LongSerializer.class);
		props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, valueSerilizer);
		return new KafkaTemplate<>(new DefaultKafkaProducerFactory<>(props));
	}
	
}
