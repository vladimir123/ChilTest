package com.example.chiltest.di

import com.example.chiltest.BuildConfig
import com.example.chiltest.data.api.GiphyApi
import com.example.chiltest.data.repository.GifRepositoryImpl
import com.example.chiltest.domain.repository.GifRepository
import com.example.chiltest.domain.usecase.GetGifByIdUseCase
import com.example.chiltest.domain.usecase.SearchGifsUseCase
import com.example.chiltest.presentation.detail.DetailViewModel
import com.example.chiltest.presentation.search.SearchViewModel
import com.example.chiltest.util.Constants
import com.example.chiltest.util.NetworkMonitor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val appModule = module {

    single {
        OkHttpClient.Builder()
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = if (BuildConfig.DEBUG) {
                        HttpLoggingInterceptor.Level.BODY
                    } else {
                        HttpLoggingInterceptor.Level.NONE
                    }
                }
            )
            .build()
    }

    single<GiphyApi> {
        Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GiphyApi::class.java)
    }

    single<GifRepository> {
        GifRepositoryImpl(api = get(), apiKey = BuildConfig.GIPHY_API_KEY)
    }

    factory { SearchGifsUseCase(repository = get()) }
    factory { GetGifByIdUseCase(repository = get()) }

    single { NetworkMonitor(context = androidContext()) }

    viewModel { SearchViewModel(searchGifsUseCase = get(), networkMonitor = get()) }
    viewModel { DetailViewModel(savedStateHandle = get(), getGifByIdUseCase = get()) }
}
