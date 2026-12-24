import { Property } from "java:io.micronaut.context.annotation";
import { MicronautTest } from "java:io.micronaut.test.extensions.junit5.annotation";
import { Inject } from "java:jakarta.inject";
import { Assertions, Test } from "java:org.junit.jupiter.api";
import { Order } from "../../model/Order";
import { receive } from "../../Receive";
import { OrderController as OrderPublisherController } from "../publisher/OrderController";
import { OrderPublishers } from "../publisher/OrderPublishers";
import { OrderProcessor } from "../topics/OrderProcessor";
import { SomeBean } from "../topics/SomeBean";
import { TopicsBean } from "../topics/TopicsBean";
import { FilteredOrderController } from "./FilteredOrderController";
import { GroupOrderController } from "./GroupOrderController";
import { OrderController } from "./OrderController";
import { OrderSubscribers } from "./OrderSubscribers";
import { TransformedOrderController } from "./TransformedOrderController";

@Property({ name: "spec.name", value: "TopicInjectionTest" })
@MicronautTest
export class TopicInjectionTest {
    @Inject private topicsBean!: TopicsBean;
    @Inject private someBean!: SomeBean;
    @Inject private orderProcessor!: OrderProcessor;
    @Inject private orderPublishers!: OrderPublishers;
    @Inject private orderController!: OrderPublisherController;
    @Inject private orderSubscribers!: OrderSubscribers;
    @Inject private orderSubscriberController!: OrderController;
    @Inject private filteredOrderController!: FilteredOrderController;
    @Inject private groupOrderController!: GroupOrderController;
    @Inject private transformedOrderController!: TransformedOrderController;

    @Test
    testInjectNamedTopic(): void {
        Assertions.assertEquals("people", this.topicsBean.getPeople().getName());
        Assertions.assertEquals("orders", this.topicsBean.getOrders().getName());
        Assertions.assertEquals("orders", this.someBean.getTopic().getName());
        Assertions.assertEquals("orders", this.topicsBean.getTopic().getName());
        Assertions.assertEquals("orders", this.orderProcessor.getOrders().getName());
        // the "Customers" session owns a different topic named "orders"
        Assertions.assertNotEquals(this.topicsBean.getOrders().getService(), this.topicsBean.getTopic().getService());
        Assertions.assertEquals(this.topicsBean.getTopic().getService(), this.orderProcessor.getOrders().getService());
    }

    @Test
    async testPublishAndSubscribe(): Promise<void> {
        const { orderSubscribers } = this;
        await this.orderPublishers.getOrders().publish(new Order(1, "homer", "AB1234"));

        Assertions.assertEquals("AB1234", (await receive(orderSubscribers.orders)).productId);
        Assertions.assertEquals("AB1234", (await receive(orderSubscribers.subscriber)).productId);
        Assertions.assertEquals("AB1234", (await receive(this.orderSubscriberController.getTopic())).productId);
        Assertions.assertEquals("AB1234", (await receive(orderSubscribers.filteredOrders)).productId);
        Assertions.assertEquals("AB1234", (await receive(this.filteredOrderController.getTopic())).productId);
        Assertions.assertEquals("AB1234", await receive(orderSubscribers.productIds));
        Assertions.assertEquals("AB1234", await receive(this.transformedOrderController.getTopic()));

        // the two subscribers of the "accounts" group share the messages of the topic: one of them receives the order
        const received = await Promise.race([receive(orderSubscribers.accountOrders), receive(this.groupOrderController.getTopic())]);
        Assertions.assertEquals("AB1234", received.productId);

        await this.orderPublishers.getPublisher().publish(new Order(2, "marge", "XY9999"));
        await this.orderController.getTopic().publish(new Order(3, "bart", "AB1234"));

        // the filtered subscribers only receive the orders of product AB1234
        Assertions.assertEquals(3, (await receive(orderSubscribers.filteredOrders)).orderId);
        Assertions.assertEquals(3, (await receive(this.filteredOrderController.getTopic())).orderId);
        Assertions.assertEquals(2, (await receive(orderSubscribers.orders)).orderId);
        Assertions.assertEquals(3, (await receive(orderSubscribers.orders)).orderId);
    }

    @Test
    async testPublishAndSubscribeInSession(): Promise<void> {
        await this.orderPublishers.getCustomerOrders().publish(new Order(4, "lisa", "AB1234"));
        Assertions.assertEquals(4, (await receive(this.orderSubscribers.customerOrders)).orderId);
    }
}
