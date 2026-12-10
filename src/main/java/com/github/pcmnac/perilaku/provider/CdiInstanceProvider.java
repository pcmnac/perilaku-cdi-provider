package com.github.pcmnac.perilaku.provider;

import jakarta.enterprise.inject.spi.CDI;

public class CdiInstanceProvider implements InstanceProvider {

  @Override
  public Object get(Class<?> type) throws Exception {
    return CDI.current().select(type).get();
  }
}
