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
public final class DeleteAllNotificationsUseCase_Factory implements Factory<DeleteAllNotificationsUseCase> {
  private final Provider<NotificationInboxRepository> repositoryProvider;

  private DeleteAllNotificationsUseCase_Factory(
      Provider<NotificationInboxRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public DeleteAllNotificationsUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static DeleteAllNotificationsUseCase_Factory create(
      Provider<NotificationInboxRepository> repositoryProvider) {
    return new DeleteAllNotificationsUseCase_Factory(repositoryProvider);
  }

  public static DeleteAllNotificationsUseCase newInstance(NotificationInboxRepository repository) {
    return new DeleteAllNotificationsUseCase(repository);
  }
}
