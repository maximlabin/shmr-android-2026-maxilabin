package ru.labinmaxim.financeapp.di

import javax.inject.Qualifier

/** Marks the IO [kotlinx.coroutines.CoroutineDispatcher] for network/disk work. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

/** Marks the CPU [kotlinx.coroutines.CoroutineDispatcher] for computation. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DefaultDispatcher
