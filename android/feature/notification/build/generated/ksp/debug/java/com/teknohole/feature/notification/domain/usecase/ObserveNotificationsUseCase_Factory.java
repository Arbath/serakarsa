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
public final class ObserveNotificationsUseCase_Factory implements Factory<ObserveNotificationsUseCase> {
  private final Provider<NotificationInboxRepository> repositoryProvider;

  private ObserveNotificationsUseCase_Factory(
      Provider<NotificationInboxRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public ObserveNotificationsUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static ObserveNotificationsUseCase_Factory create(
      Provider<NotificationInboxRepository> repositoryProvider) {
    return new ObserveNotificationsUseCase_Factory(repositoryProvider);
  }

  public static ObserveNotificationsUseCase newInstance(NotificationInboxRepository repository) {
    return new ObserveNotificationsUseCase(repository);
  }
}
