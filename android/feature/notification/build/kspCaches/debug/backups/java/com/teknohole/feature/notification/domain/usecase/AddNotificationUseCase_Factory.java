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
public final class AddNotificationUseCase_Factory implements Factory<AddNotificationUseCase> {
  private final Provider<NotificationInboxRepository> repositoryProvider;

  private AddNotificationUseCase_Factory(Provider<NotificationInboxRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public AddNotificationUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static AddNotificationUseCase_Factory create(
      Provider<NotificationInboxRepository> repositoryProvider) {
    return new AddNotificationUseCase_Factory(repositoryProvider);
  }

  public static AddNotificationUseCase newInstance(NotificationInboxRepository repository) {
    return new AddNotificationUseCase(repository);
  }
}
