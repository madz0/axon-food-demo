package io.axoniq.foodordering.query;

import io.axoniq.foodordering.coreapi.FoodCartCreatedExternalEvent;
import org.axonframework.eventhandling.EventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ExternalConsumer {

  private final Logger log = LoggerFactory.getLogger(ExternalConsumer.class);

  @EventHandler
  public void on(FoodCartCreatedExternalEvent foodCartCreatedExternalEvent) {
    log.info("received second event {}", foodCartCreatedExternalEvent);
  }
}
