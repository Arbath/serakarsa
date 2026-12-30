package com.teknohole.feature.notification.domain.usecase;

import com.teknohole.core.domain.repository.NotificationInboxRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class MarkNotificationReadUseCase_Factory implements Factory<MarkNotificationReadUseCase> {
  private final Provider<NotificationInboxRepository> repositoryProvider;

  private MarkNotificationReadUseCase_Factory(
      Provider<NotificationInboxRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public MarkNotificationReadUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static MarkNotificationReadUseCase_Factory create(
      Provider<NotificationInboxRepository> repositoryProvider) {
    return new MarkNotificationReadUseCase_Factory(repositoryProvider);
  }

  public static MarkNotificationReadUseCase newInstance(NotificationInboxRepository repository) {
    return new MarkNotificationReadUseCase(repository);
  }
}
