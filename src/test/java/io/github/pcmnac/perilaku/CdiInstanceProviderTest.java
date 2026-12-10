package io.github.pcmnac.perilaku;

import static io.github.pcmnac.perilaku.Perilaku.$;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.pcmnac.perilaku.annotation.Behavior;
import io.github.pcmnac.perilaku.annotation.BehaviorOf;
import io.github.pcmnac.perilaku.annotation.Domain;
import io.github.pcmnac.perilaku.provider.CdiInstanceProvider;
import io.github.pcmnac.perilaku.provider.InstanceProvider;
import io.github.pcmnac.perilaku.test.Log;
import io.github.pcmnac.perilaku.test.LoggingProducer;
import jakarta.inject.Inject;
import java.util.ServiceLoader;
import org.jboss.weld.environment.se.Weld;
import org.jboss.weld.environment.se.WeldContainer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;

class CdiInstanceProviderTest {

  // domain objects
  public static class Account {
    public String number;
    public double amount;
  }

  public static class PremiumAccount extends Account {}

  // behavior whose implementation has CDI injection points
  @Behavior
  public interface Printer {
    String print();

    Logger logger();
  }

  @BehaviorOf(Account.class)
  public static class ConsoleAccountPrinter implements Printer {
    @Domain private Account account;

    @Inject @Log private Logger log;

    @Override
    public String print() {
      log.info("Account: {}", account.number);
      return "Account: " + account.number;
    }

    @Override
    public Logger logger() {
      return log;
    }
  }

  @Behavior
  public interface Serializer {
    String serialize();
  }

  @BehaviorOf(Account.class)
  public static class JsonAccountSerializer implements Serializer {
    @Domain Account account;

    @Override
    public String serialize() {
      return "{ number: \"" + account.number + "\", amount: " + account.amount + " }";
    }
  }

  private static Weld weld;
  private static WeldContainer container;

  @BeforeAll
  static void startContainer() {
    weld =
        new Weld()
            .disableDiscovery()
            .addBeanClasses(
                ConsoleAccountPrinter.class, JsonAccountSerializer.class, LoggingProducer.class);
    container = weld.initialize();
    Perilaku.registerAll(
        ConsoleAccountPrinter.class,
        JsonAccountSerializer.class); // no scanning: reflections is optional
  }

  @AfterAll
  static void stopContainer() {
    container.shutdown();
  }

  private static Account premiumAccount() {
    Account account = new PremiumAccount();
    account.number = "123456";
    account.amount = 1000.65;
    return account;
  }

  @Test
  void isDiscoveredThroughServiceLoader() {
    assertThat(ServiceLoader.load(InstanceProvider.class).findFirst())
        .containsInstanceOf(CdiInstanceProvider.class);
  }

  @Test
  void createsTheInstanceThroughTheContainer() throws Exception {
    Object instance = new CdiInstanceProvider().get(JsonAccountSerializer.class);

    assertThat(instance).isInstanceOf(JsonAccountSerializer.class);
  }

  @Test
  void behaviorsGetTheirCdiInjectionPointsAndTheDomainObject() {
    Printer printer = $(premiumAccount()).get(Printer.class);

    assertThat(printer.logger()).isNotNull();
    assertThat(printer.logger().getName()).isEqualTo(ConsoleAccountPrinter.class.getName());
    assertThat(printer.print()).isEqualTo("Account: 123456");
  }

  @Test
  void worksForBehaviorsWithoutInjectionPoints() {
    assertThat($(premiumAccount()).get(Serializer.class).serialize())
        .isEqualTo("{ number: \"123456\", amount: 1000.65 }");
  }
}
