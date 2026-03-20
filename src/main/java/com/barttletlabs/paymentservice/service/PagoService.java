package com.barttletlabs.paymentservice.service;

import com.barttletlabs.paymentservice.dto.PedidoEvent;
import com.barttletlabs.paymentservice.entity.Pago;
import com.barttletlabs.paymentservice.repository.PagoRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class PagoService {

    private final PagoRepository pagoRepository;
    private final RabbitTemplate rabbitTemplate;

    // Buzón central
    public static final String EXCHANGE_NAME = "pizzeria.exchange";

    public PagoService(PagoRepository pagoRepository, RabbitTemplate rabbitTemplate) {
        this.pagoRepository = pagoRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Procesa el pago simulando una pasarela bancaria.
     * Dependiendo del resultado (aprobado o sin fondos), publica un evento de respuesta
     * en RabbitMQ para continuar la Saga o detonar la compensación.
     */
    public void procesarPago(PedidoEvent pedido) {
        Pago pago = new Pago();
        pago.setPedidoId(pedido.getId());
        pago.setMonto(pedido.getPrecio());

        String routingKey;

        // Lógica de negocio simulada
        // Suponemos que la  tarjeta tiene menos de 20 pesos
        if (pedido.getPrecio() > 20.0) {
            pago.setEstado("RECHAZADO");
            routingKey = "pago.rechazado";
            System.out.println("❌ Pago RECHAZADO por falta de fondos. Pedido: " + pedido.getId());
        } else {
            pago.setEstado("APROBADO");
            routingKey = "pago.aprobado";
            System.out.println("✅ Pago APROBADO exitosamente. Pedido: " + pedido.getId());
        }

        // Guardamos el pago en H2 del payment-service
        Pago pagoGuardado = pagoRepository.save(pago);

        // Publicamos evento a RabbitMQ
        rabbitTemplate.convertAndSend(EXCHANGE_NAME, routingKey, pagoGuardado);
    }
}
