package io.github.pcmnac.perilaku.cdi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.pcmnac.perilaku.BehaviorRegistry;
import io.github.pcmnac.perilaku.annotation.Behavior;
import io.github.pcmnac.perilaku.annotation.BehaviorOf;
import io.github.pcmnac.perilaku.annotation.Domain;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.weld.environment.se.Weld;
import org.jboss.weld.environment.se.WeldContainer;
import org.junit.jupiter.api.Test;

class PerilakuExtensionTest {

  public static class Customer {
    final String name;

    public Customer(String name) {
      this.name = name;
    }
  }

  public static class Greeter {
    String greeting() {
      return "Hello";
    }
  }

  @Behavior
  public interface Welcome {
    String message();
  }

  /** No scope annotation: the extension makes it @Dependent. Has a CDI injection point. */
  @BehaviorOf(Customer.class)
  public static class FriendlyWelcome implements Welcome {
    @Inject Greeter greeter;
    @Domain Customer customer;

    @Override
    public String message() {
      return greeter.greeting() + ", " + customer.name;
    }
  }

  @ApplicationScoped
  @BehaviorOf(Customer.class)
  public static class ScopedWelcome implements Welcome {
    @Override
    public String message() {
      return "never";
    }
  }

  @Test
  void registersBehaviorsAndProducesTheRegistry() {
    try (WeldContainer container =
        new Weld()
            .disableDiscovery()
            .addExtension(new PerilakuExtension())
            .addBeanClasses(Greeter.class, FriendlyWelcome.class)
            .initialize()) {
      BehaviorRegistry registry = container.select(BehaviorRegistry.class).get();

      assertThat(registry.get(new Customer("Ana"), Welcome.class).message())
          .isEqualTo("Hello, Ana");
      assertThat(container.select(BehaviorRegistry.class).get()).isSameAs(registry);
    }
  }

  @Test
  void anInjectedRegistryWorksInABean() {
    try (WeldContainer container =
        new Weld()
            .disableDiscovery()
            .addExtension(new PerilakuExtension())
            .addBeanClasses(Greeter.class, FriendlyWelcome.class, Consumer.class)
            .initialize()) {
      assertThat(container.select(Consumer.class).get().welcome("Bia")).isEqualTo("Hello, Bia");
    }
  }

  @jakarta.enterprise.context.ApplicationScoped
  public static class Consumer {
    @Inject BehaviorRegistry registry;

    String welcome(String name) {
      return registry.get(new Customer(name), Welcome.class).message();
    }
  }

  @Test
  void aNormalScopedBehaviorIsRejectedAtDeployment() {
    Weld weld =
        new Weld()
            .disableDiscovery()
            .addExtension(new PerilakuExtension())
            .addBeanClasses(ScopedWelcome.class);
    assertThatThrownBy(weld::initialize).hasMessageContaining("must be @Dependent");
  }
}
