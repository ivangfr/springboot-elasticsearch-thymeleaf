package com.ivanfranchin.productui.client;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.service.registry.HttpServiceGroup;
import org.springframework.web.service.registry.ImportHttpServices;

@Configuration
@ImportHttpServices(
    group = "product-api",
    types = ProductApiClient.class,
    clientType = HttpServiceGroup.ClientType.REST_CLIENT)
public class ProductApiClientConfig {}
