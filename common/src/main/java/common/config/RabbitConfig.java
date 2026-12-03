package common.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Bean
    public TopicExchange ecommerceExchange() {
        return new TopicExchange(RabbitNames.EXCHANGE, true, false);
    }

    @Bean
    public DirectExchange ecommerceDlx() {
        return new DirectExchange(RabbitNames.DLX, true, false);
    }

    @Bean
    public Queue filaPagamento() {
        return QueueBuilder.durable(RabbitNames.FILA_PAGAMENTO)
                .deadLetterExchange(RabbitNames.DLX)
                .deadLetterRoutingKey(RabbitNames.RK_PAGAMENTO_DLQ)
                .build();
    }

    @Bean
    public Queue filaPagamentoDlq() {
        return QueueBuilder.durable(RabbitNames.FILA_PAGAMENTO_DLQ).build();
    }

    @Bean
    public Queue filaFiscal() {
        return QueueBuilder.durable(RabbitNames.FILA_FISCAL).build();
    }

    @Bean
    public Queue filaEstoque() {
        return QueueBuilder.durable(RabbitNames.FILA_ESTOQUE).build();
    }

    @Bean
    public Queue filaEntrega() {
        return QueueBuilder.durable(RabbitNames.FILA_ENTREGA).build();
    }

    @Bean
    public Queue filaEmail() {
        return QueueBuilder.durable(RabbitNames.FILA_EMAIL).build();
    }

    @Bean
    public Queue filaCompraConcluida() {
        return QueueBuilder.durable(RabbitNames.FILA_COMPRA_CONCLUIDA).build();
    }

    @Bean
    public Binding bindingPagamento(Queue filaPagamento, TopicExchange ecommerceExchange) {
        return BindingBuilder.bind(filaPagamento).to(ecommerceExchange).with(RabbitNames.RK_PAGAMENTO);
    }

    @Bean
    public Binding bindingFiscal(Queue filaFiscal, TopicExchange ecommerceExchange) {
        return BindingBuilder.bind(filaFiscal).to(ecommerceExchange).with(RabbitNames.RK_FISCAL);
    }

    @Bean
    public Binding bindingEstoque(Queue filaEstoque, TopicExchange ecommerceExchange) {
        return BindingBuilder.bind(filaEstoque).to(ecommerceExchange).with(RabbitNames.RK_ESTOQUE);
    }

    @Bean
    public Binding bindingEntrega(Queue filaEntrega, TopicExchange ecommerceExchange) {
        return BindingBuilder.bind(filaEntrega).to(ecommerceExchange).with(RabbitNames.RK_ENTREGA);
    }

    @Bean
    public Binding bindingEmail(Queue filaEmail, TopicExchange ecommerceExchange) {
        return BindingBuilder.bind(filaEmail).to(ecommerceExchange).with(RabbitNames.RK_EMAIL);
    }

    @Bean
    public Binding bindingCompraConcluida(Queue filaCompraConcluida, TopicExchange ecommerceExchange) {
        return BindingBuilder.bind(filaCompraConcluida).to(ecommerceExchange).with(RabbitNames.RK_COMPRA_CONCLUIDA);
    }

    @Bean
    public Binding bindingPagamentoDlq(Queue filaPagamentoDlq, DirectExchange ecommerceDlx) {
        return BindingBuilder.bind(filaPagamentoDlq).to(ecommerceDlx).with(RabbitNames.RK_PAGAMENTO_DLQ);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.findAndRegisterModules();
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter(mapper);
        if (converter.getJavaTypeMapper() instanceof DefaultJackson2JavaTypeMapper typeMapper) {
            typeMapper.setTrustedPackages("*");
        }
        return converter;
    }
}
