package co.edu.iub.mibolsillo.di

import co.edu.iub.mibolsillo.data.remote.AsistenteApi
import co.edu.iub.mibolsillo.data.remote.SmsApi
import co.edu.iub.mibolsillo.data.repository.AsistenteRepositoryImpl
import co.edu.iub.mibolsillo.data.repository.SmsRepositoryImpl
import co.edu.iub.mibolsillo.domain.repository.AsistenteRepository
import co.edu.iub.mibolsillo.domain.repository.SmsRepository
import co.edu.iub.mibolsillo.domain.usecase.AgregarRemitenteUseCase
import co.edu.iub.mibolsillo.domain.usecase.BorrarHistorialUseCase
import co.edu.iub.mibolsillo.domain.usecase.CambiarRemitenteUseCase
import co.edu.iub.mibolsillo.domain.usecase.EliminarRemitenteUseCase
import co.edu.iub.mibolsillo.domain.usecase.ConfirmarDetectadoUseCase
import co.edu.iub.mibolsillo.domain.usecase.ConfirmarTodosUseCase
import co.edu.iub.mibolsillo.domain.usecase.DeshacerMovimientoUseCase
import co.edu.iub.mibolsillo.domain.usecase.EnviarDetectadoUseCase
import co.edu.iub.mibolsillo.domain.usecase.EnviarMensajeUseCase
import co.edu.iub.mibolsillo.domain.usecase.GuardarConfigSmsUseCase
import co.edu.iub.mibolsillo.domain.usecase.IgnorarDetectadoUseCase
import co.edu.iub.mibolsillo.domain.usecase.ListarDetectadosUseCase
import co.edu.iub.mibolsillo.domain.usecase.ObtenerConfigSmsUseCase
import co.edu.iub.mibolsillo.domain.usecase.ObtenerDetectadoUseCase
import co.edu.iub.mibolsillo.domain.usecase.ObtenerHistorialUseCase
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import retrofit2.Retrofit

// Módulo propio de SMS y asistente (no toca los módulos del resto de la app).
// Usa el Retrofit que ya provee NetworkModule.
@Module
@InstallIn(SingletonComponent::class)
abstract class SmsModule {

    @Binds
    @Singleton
    abstract fun bindSmsRepository(impl: SmsRepositoryImpl): SmsRepository

    @Binds
    @Singleton
    abstract fun bindAsistenteRepository(impl: AsistenteRepositoryImpl): AsistenteRepository

    companion object {

        @Provides
        @Singleton
        fun provideSmsApi(retrofit: Retrofit): SmsApi = retrofit.create(SmsApi::class.java)

        @Provides
        @Singleton
        fun provideAsistenteApi(retrofit: Retrofit): AsistenteApi = retrofit.create(AsistenteApi::class.java)

        @Provides
        fun provideObtenerConfigSmsUseCase(repository: SmsRepository) = ObtenerConfigSmsUseCase(repository)

        @Provides
        fun provideGuardarConfigSmsUseCase(repository: SmsRepository) = GuardarConfigSmsUseCase(repository)

        @Provides
        fun provideCambiarRemitenteUseCase(repository: SmsRepository) = CambiarRemitenteUseCase(repository)

        @Provides
        fun provideAgregarRemitenteUseCase(repository: SmsRepository) = AgregarRemitenteUseCase(repository)

        @Provides
        fun provideEliminarRemitenteUseCase(repository: SmsRepository) = EliminarRemitenteUseCase(repository)

        @Provides
        fun provideEnviarDetectadoUseCase(repository: SmsRepository) = EnviarDetectadoUseCase(repository)

        @Provides
        fun provideListarDetectadosUseCase(repository: SmsRepository) = ListarDetectadosUseCase(repository)

        @Provides
        fun provideObtenerDetectadoUseCase(repository: SmsRepository) = ObtenerDetectadoUseCase(repository)

        @Provides
        fun provideConfirmarDetectadoUseCase(repository: SmsRepository) = ConfirmarDetectadoUseCase(repository)

        @Provides
        fun provideIgnorarDetectadoUseCase(repository: SmsRepository) = IgnorarDetectadoUseCase(repository)

        @Provides
        fun provideConfirmarTodosUseCase(repository: SmsRepository) = ConfirmarTodosUseCase(repository)

        @Provides
        fun provideEnviarMensajeUseCase(repository: AsistenteRepository) = EnviarMensajeUseCase(repository)

        @Provides
        fun provideObtenerHistorialUseCase(repository: AsistenteRepository) = ObtenerHistorialUseCase(repository)

        @Provides
        fun provideBorrarHistorialUseCase(repository: AsistenteRepository) = BorrarHistorialUseCase(repository)

        @Provides
        fun provideDeshacerMovimientoUseCase(repository: AsistenteRepository) = DeshacerMovimientoUseCase(repository)
    }
}
