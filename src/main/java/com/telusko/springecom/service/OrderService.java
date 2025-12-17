package com.telusko.springecom.service;


import com.telusko.springecom.model.Order;
import com.telusko.springecom.model.OrderItem;
import com.telusko.springecom.model.Product;
import com.telusko.springecom.model.dto.OrderItemRequest;
import com.telusko.springecom.model.dto.OrderItemResponse;
import com.telusko.springecom.model.dto.OrderRequest;
import com.telusko.springecom.model.dto.OrderResponse;
import com.telusko.springecom.repo.OrderRepo;
import com.telusko.springecom.repo.ProductRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {
    @Autowired
    private ProductRepo productRepo;

    @Autowired
    private OrderRepo orderRepo;

    public OrderResponse placeOrder(OrderRequest orderRequest) {

        Order order=new Order();
        String orderId="ORD"+UUID.randomUUID().toString().substring(0,8).toUpperCase();
        order.setOrderId(orderId);
        order.setCustomerName(orderRequest.customerName());
        order.setEmail(orderRequest.email());
        order.setStatus("PLACED");
        order.setOrderDate(LocalDate.now());
        List<OrderItem> OrderItems=new ArrayList<>();

        for(OrderItemRequest itemReq: orderRequest.items()){
            Product product=productRepo.findById(itemReq.productId()).orElseThrow(()-> new RuntimeException("product not found"));

            product.setStockQuantity(product.getStockQuantity() - itemReq.quantity());
            productRepo.save(product);

            OrderItem orderItem=OrderItem.builder()
                    .product(product)
                    .quantity(itemReq.quantity())
                    .totalPrice(product.getPrice().multiply(BigDecimal.valueOf(itemReq.quantity())))
                    .order(order)
                    .build();

            OrderItems.add(orderItem);

        }

        order.setOrderItems(OrderItems);
        Order savedOrder=orderRepo.save(order);

        List<OrderItemResponse> itemResponses = new ArrayList<>();
        for(OrderItem item: order.getOrderItems()){

            OrderItemResponse orderItemsResponse = new OrderItemResponse(item.getProduct().getName(),item.getQuantity(),item.getTotalPrice());
            itemResponses.add(orderItemsResponse);
        }

        OrderResponse orderResponse = new OrderResponse(savedOrder.getOrderId()
        ,savedOrder.getCustomerName(),savedOrder.getEmail(),savedOrder.getStatus(),savedOrder.getOrderDate(),itemResponses);

        return orderResponse;
    }



    public List<OrderResponse> getAllOrderResponses() {

        List<OrderResponse> orderResponses= new ArrayList<>();
        List<Order> orders=orderRepo.findAll();
        for(Order order: orders){

            List<OrderItemResponse> orderItemsResponses=new ArrayList<>();
            List<OrderItem> orderItems=order.getOrderItems();
            for(OrderItem item: orderItems){
                OrderItemResponse orderItemResponse=new OrderItemResponse(item.getProduct().getName(),item.getQuantity(),item.getTotalPrice());
                orderItemsResponses.add(orderItemResponse);
            }



            OrderResponse orderResponse= new OrderResponse(order.getOrderId(),order.getCustomerName(),order.getEmail(),
                                                           order.getStatus(),order.getOrderDate(),orderItemsResponses);


        }



        return orderResponses;
    }
}
