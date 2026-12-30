package com.teknohole.feature.notification.presentation.notification;

import com.teknohole.feature.notification.domain.usecase.AddNotificationUseCase;
import com.teknohole.feature.notification.domain.usecase.DeleteAllNotificationsUseCase;
import com.teknohole.feature.notification.domain.usecase.DeleteNotificationUseCase;
import com.teknohole.feature.notification.domain.usecase.MarkAllNotificationsReadUseCase;
import com.teknohole.feature.notification.domain.usecase.MarkNotificationReadUseCase;
import com.teknohole.feature.notification.domain.usecase.ObserveNotificationsUseCase;
import com.teknohole.feature.notification.domain.usecase.RefreshNotificationsUseCase;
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
public final class NotificationViewModel_Factory implements Factory<NotificationViewModel> {
  private final Provider<ObserveNotificationsUseCase> observeNotificationsUseCaseProvider;

  private final Provider<MarkNotificationReadUseCase> markNotificationReadUseCaseProvider;

  private final Provider<MarkAllNotificationsReadUseCase> markAllNotificationsReadUseCaseProvider;

  private final Provider<DeleteNotificationUseCase> deleteNotificationUseCaseProvider;

  private final Provider<DeleteAllNotificationsUseCase> deleteAllNotificationsUseCaseProvider;

  private final Provider<AddNotificationUseCase> addNotificationUseCaseProvider;

  private final Provider<RefreshNotificationsUseCase> refreshNotificationsUseCaseProvider;

  private NotificationViewModel_Factory(
      Provider<ObserveNotificationsUseCase> observeNotificationsUseCaseProvider,
      Provider<MarkNotificationReadUseCase> markNotificationReadUseCaseProvider,
      Provider<MarkAllNotificationsReadUseCase> markAllNotificationsReadUseCaseProvider,
      Provider<DeleteNotificationUseCase> deleteNotificationUseCaseProvider,
      Provider<DeleteAllNotificationsUseCase> deleteAllNotificationsUseCaseProvider,
      Provider<AddNotificationUseCase> addNotificationUseCaseProvider,
      Provider<RefreshNotificationsUseCase> refreshNotificationsUseCaseProvider) {
    this.observeNotificationsUseCaseProvider = observeNotificationsUseCaseProvider;
    this.markNotificationReadUseCaseProvider = markNotificationReadUseCaseProvider;
    this.markAllNotificationsReadUseCaseProvider = markAllNotificationsReadUseCaseProvider;
    this.deleteNotificationUseCaseProvider = deleteNotificationUseCaseProvider;
    this.deleteAllNotificationsUseCaseProvider = deleteAllNotificationsUseCaseProvider;
    this.addNotificationUseCaseProvider = addNotificationUseCaseProvider;
    this.refreshNotificationsUseCaseProvider = refreshNotificationsUseCaseProvider;
  }

  @Override
  public NotificationViewModel get() {
    return newInstance(observeNotificationsUseCaseProvider.get(), markNotificationReadUseCaseProvider.get(), markAllNotificationsReadUseCaseProvider.get(), deleteNotificationUseCaseProvider.get(), deleteAllNotificationsUseCaseProvider.get(), addNotificationUseCaseProvider.get(), refreshNotificationsUseCaseProvider.get());
  }

  public static NotificationViewModel_Factory create(
      Provider<ObserveNotificationsUseCase> observeNotificationsUseCaseProvider,
      Provider<MarkNotificationReadUseCase> markNotificationReadUseCaseProvider,
      Provider<MarkAllNotificationsReadUseCase> markAllNotificationsReadUseCaseProvider,
      Provider<DeleteNotificationUseCase> deleteNotificationUseCaseProvider,
      Provider<DeleteAllNotificationsUseCase> deleteAllNotificationsUseCaseProvider,
      Provider<AddNotificationUseCase> addNotificationUseCaseProvider,
      Provider<RefreshNotificationsUseCase> refreshNotificationsUseCaseProvider) {
    return new NotificationViewModel_Factory(observeNotificationsUseCaseProvider, markNotificationReadUseCaseProvider, markAllNotificationsReadUseCaseProvider, deleteNotificationUseCaseProvider, deleteAllNotificationsUseCaseProvider, addNotificationUseCaseProvider, refreshNotificationsUseCaseProvider);
  }

  public static NotificationViewModel newInstance(
      ObserveNotificationsUseCase observeNotificationsUseCase,
      MarkNotificationReadUseCase markNotificationReadUseCase,
      MarkAllNotificationsReadUseCase markAllNotificationsReadUseCase,
      DeleteNotificationUseCase deleteNotificationUseCase,
      DeleteAllNotificationsUseCase deleteAllNotificationsUseCase,
      AddNotificationUseCase addNotificationUseCase,
      RefreshNotificationsUseCase refreshNotificationsUseCase) {
    return new NotificationViewModel(observeNotificationsUseCase, markNotificationReadUseCase, markAllNotificationsReadUseCase, deleteNotificationUseCase, deleteAllNotificationsUseCase, addNotificationUseCase, refreshNotificationsUseCase);
  }
}
