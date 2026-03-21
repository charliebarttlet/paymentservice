package com.barttletlabs.paymentservice.listener;

import com.barttletlabs.paymentservice.dto.PedidoEvent;
import com.barttletlabs.paymentservice.service.PagoService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PagoListener {

    private final PagoService pagoService;

    public PagoListener(PagoService pagoService) {
        this.pagoService = pagoService;
    }

    @RabbitListener(queues = "pagos.queue")
    public void recibirPedido(PedidoEvent pedido) {
        System.out.println("💳 Recibiendo solicitud de cobro para el pedido ID: " + pedido.getId());
        // El servicio ahora es quien procesa el mensaje
        pagoService.procesarPago(pedido);
    }
}
