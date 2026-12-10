package io.github.pcmnac.perilaku.cdi;

import io.github.pcmnac.perilaku.BehaviorRegistry;
import io.github.pcmnac.perilaku.annotation.BehaviorOf;
import io.github.pcmnac.perilaku.provider.CdiInstanceProvider;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.inject.spi.AfterBeanDiscovery;
import jakarta.enterprise.inject.spi.BeanManager;
import jakarta.enterprise.inject.spi.Extension;
import jakarta.enterprise.inject.spi.ProcessAnnotatedType;
import jakarta.enterprise.inject.spi.WithAnnotations;
import jakarta.inject.Singleton;
import java.lang.annotation.Annotation;
import java.util.ArrayList;
import java.util.List;

/**
 * Registers every {@link BehaviorOf} class found during CDI bean discovery and produces a {@link
 * BehaviorRegistry} bean that creates behavior instances through CDI ({@code @Inject
 * BehaviorRegistry registry}). Behavior classes without a scope become {@code @Dependent}; a normal
 * scope (for example {@code @ApplicationScoped}) is rejected at deployment, because the registry
 * writes the domain object into the instance it gets.
 */
public class PerilakuExtension implements Extension {

  private final List<Class<?>> behaviors = new ArrayList<>();
  private final List<Throwable> errors = new ArrayList<>();

  <T> void collect(
      @Observes @WithAnnotations(BehaviorOf.class) ProcessAnnotatedType<T> event,
      BeanManager beanManager) {
    Class<T> type = event.getAnnotatedType().getJavaClass();
    if (!type.isAnnotationPresent(BehaviorOf.class)) {
      return;
    }
    for (Annotation annotation : event.getAnnotatedType().getAnnotations()) {
      if (beanManager.isNormalScope(annotation.annotationType())) {
        errors.add(
            new IllegalStateException(
                type.getName()
                    + " is a behavior, so it must be @Dependent: a normal scope would make the"
                    + " domain object land on a shared client proxy"));
        return;
      }
    }
    if (event.getAnnotatedType().getAnnotations().stream()
        .noneMatch(a -> beanManager.isScope(a.annotationType()))) {
      event.configureAnnotatedType().add(Dependent.Literal.INSTANCE);
    }
    behaviors.add(type);
  }

  void produceRegistry(@Observes AfterBeanDiscovery event) {
    errors.forEach(event::addDefinitionError);
    BehaviorRegistry registry = new BehaviorRegistry(new CdiInstanceProvider());
    registry.registerAll(behaviors.toArray(Class<?>[]::new));
    event
        .addBean()
        .types(BehaviorRegistry.class, Object.class)
        .scope(Singleton.class)
        .createWith(context -> registry);
  }
}
