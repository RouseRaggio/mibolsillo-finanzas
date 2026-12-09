package co.edu.iub.mibolsillo.di

import co.edu.iub.mibolsillo.data.repository.AuthRepositoryImpl
import co.edu.iub.mibolsillo.data.repository.CategoriaRepositoryImpl
import co.edu.iub.mibolsillo.data.repository.MovimientoRepositoryImpl
import co.edu.iub.mibolsillo.data.repository.PerfilRepositoryImpl
import co.edu.iub.mibolsillo.data.repository.ReporteRepositoryImpl
import co.edu.iub.mibolsillo.data.repository.ResumenRepositoryImpl
import co.edu.iub.mibolsillo.domain.repository.AuthRepository
import co.edu.iub.mibolsillo.domain.repository.CategoriaRepository
import co.edu.iub.mibolsillo.domain.repository.MovimientoRepository
import co.edu.iub.mibolsillo.domain.repository.PerfilRepository
import co.edu.iub.mibolsillo.domain.repository.ReporteRepository
import co.edu.iub.mibolsillo.domain.repository.ResumenRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindPerfilRepository(impl: PerfilRepositoryImpl): PerfilRepository

    @Binds
    @Singleton
    abstract fun bindResumenRepository(impl: ResumenRepositoryImpl): ResumenRepository

    @Binds
    @Singleton
    abstract fun bindMovimientoRepository(impl: MovimientoRepositoryImpl): MovimientoRepository

    @Binds
    @Singleton
    abstract fun bindCategoriaRepository(impl: CategoriaRepositoryImpl): CategoriaRepository

    @Binds
    @Singleton
    abstract fun bindReporteRepository(impl: ReporteRepositoryImpl): ReporteRepository
}
