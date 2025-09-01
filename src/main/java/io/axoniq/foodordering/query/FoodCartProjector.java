package io.axoniq.foodordering.query;

import io.axoniq.foodordering.coreapi.FindFoodCartQuery;
import io.axoniq.foodordering.coreapi.FoodCartCreatedEvent;
import io.axoniq.foodordering.coreapi.ProductDeselectedEvent;
import io.axoniq.foodordering.coreapi.ProductSelectedEvent;
import java.util.Collections;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class FoodCartProjector {

  private final FoodCartViewRepository foodCartViewRepository;
  private final Logger log = LoggerFactory.getLogger(FoodCartProjector.class);

  public FoodCartProjector(FoodCartViewRepository foodCartViewRepository) {
    this.foodCartViewRepository = foodCartViewRepository;
  }

  @EventHandler
  @Transactional
  public void on(FoodCartCreatedEvent event) {
    log.info("FoodCartCreatedEvent {} will be added to db", event);
    FoodCartView foodCartView = new FoodCartView(event.getFoodCartId(), Collections.emptyMap());
    foodCartViewRepository.save(foodCartView);
    /*
    if we throw an exception here the FoodCartCreatedExternalEvent wouldn't be published
    until this one is resolved
     */
    //throw new RuntimeException("fake failure");
  }

  @EventHandler
  public void on(ProductSelectedEvent event) {
    log.info("ProductSelectedEvent {} will be added to db", event);
    foodCartViewRepository
        .findById(event.getFoodCartId())
        .ifPresent(
            foodCartView -> foodCartView.addProducts(event.getProductId(), event.getQuantity()));
  }

  @EventHandler
  //transactional not necessary here, just added to test resiliency!
  @Transactional
  public void on(ProductDeselectedEvent event) {
    log.info("ProductDeselectedEvent {} will be added to db", event);
    foodCartViewRepository
        .findById(event.getFoodCartId())
        .ifPresent(
            foodCartView -> foodCartView.removeProducts(event.getProductId(), event.getQuantity()));
    /*
    If we throw an exception here, there will be an inconsistency between event source and aggregate state and our database
    axon will keep trying to repeat this event until it finishes successfully!

    If in the meantime another command is called that further changes the state, the @EventSourcingHandler will
    receive the event and update the aggregate (and event will be stored in the event store) but @EventHandler
    won't receive it until the problem is solved (after repeats) and then all the @EventHandler will receive the
    events in order to update the state in the DB!
    Note: For testing, you can simply create 2 intellij run configurations and add server.port=8081 as env variable to the
    second configuration.

    throw new RuntimeException("making error");
     */
  }

  @QueryHandler
  public FoodCartView handle(FindFoodCartQuery query) {
    log.info("handle query {}", query);
    return foodCartViewRepository.findById(query.getFoodCartId()).orElse(null);
  }
}
