package co.edu.iub.mibolsillo.di

import co.edu.iub.mibolsillo.domain.repository.AuthRepository
import co.edu.iub.mibolsillo.domain.repository.CategoriaRepository
import co.edu.iub.mibolsillo.domain.repository.MovimientoRepository
import co.edu.iub.mibolsillo.domain.repository.PerfilRepository
import co.edu.iub.mibolsillo.domain.repository.ReporteRepository
import co.edu.iub.mibolsillo.domain.repository.ResumenRepository
import co.edu.iub.mibolsillo.domain.usecase.ActualizarCategoriaUseCase
import co.edu.iub.mibolsillo.domain.usecase.ActualizarMovimientoUseCase
import co.edu.iub.mibolsillo.domain.usecase.ActualizarPerfilUseCase
import co.edu.iub.mibolsillo.domain.usecase.ActualizarPreferenciasUseCase
import co.edu.iub.mibolsillo.domain.usecase.CambiarContrasenaUseCase
import co.edu.iub.mibolsillo.domain.usecase.CerrarSesionUseCase
import co.edu.iub.mibolsillo.domain.usecase.CrearCategoriaUseCase
import co.edu.iub.mibolsillo.domain.usecase.CrearMovimientoUseCase
import co.edu.iub.mibolsillo.domain.usecase.EliminarCategoriaUseCase
import co.edu.iub.mibolsillo.domain.usecase.EliminarMovimientoUseCase
import co.edu.iub.mibolsillo.domain.usecase.IniciarSesionUseCase
import co.edu.iub.mibolsillo.domain.usecase.ListarCategoriasUseCase
import co.edu.iub.mibolsillo.domain.usecase.ListarMovimientosUseCase
import co.edu.iub.mibolsillo.domain.usecase.ObtenerMovimientoUseCase
import co.edu.iub.mibolsillo.domain.usecase.ObtenerReporteUseCase
import co.edu.iub.mibolsillo.domain.usecase.ObtenerResumenUseCase
import co.edu.iub.mibolsillo.domain.usecase.RecuperarContrasenaUseCase
import co.edu.iub.mibolsillo.domain.usecase.RegistrarUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
class UseCaseModule {

    @Provides
    fun provideRegistrarUseCase(repository: AuthRepository) = RegistrarUseCase(repository)

    @Provides
    fun provideIniciarSesionUseCase(repository: AuthRepository) = IniciarSesionUseCase(repository)

    @Provides
    fun provideRecuperarContrasenaUseCase(repository: AuthRepository) = RecuperarContrasenaUseCase(repository)

    @Provides
    fun provideCerrarSesionUseCase(repository: AuthRepository) = CerrarSesionUseCase(repository)

    @Provides
    fun provideActualizarPerfilUseCase(repository: PerfilRepository) = ActualizarPerfilUseCase(repository)

    @Provides
    fun provideCambiarContrasenaUseCase(repository: PerfilRepository) = CambiarContrasenaUseCase(repository)

    @Provides
    fun provideActualizarPreferenciasUseCase(repository: PerfilRepository) = ActualizarPreferenciasUseCase(repository)

    @Provides
    fun provideObtenerResumenUseCase(repository: ResumenRepository) = ObtenerResumenUseCase(repository)

    @Provides
    fun provideListarMovimientosUseCase(repository: MovimientoRepository) = ListarMovimientosUseCase(repository)

    @Provides
    fun provideObtenerMovimientoUseCase(repository: MovimientoRepository) = ObtenerMovimientoUseCase(repository)

    @Provides
    fun provideCrearMovimientoUseCase(repository: MovimientoRepository) = CrearMovimientoUseCase(repository)

    @Provides
    fun provideActualizarMovimientoUseCase(repository: MovimientoRepository) = ActualizarMovimientoUseCase(repository)

    @Provides
    fun provideEliminarMovimientoUseCase(repository: MovimientoRepository) = EliminarMovimientoUseCase(repository)

    @Provides
    fun provideListarCategoriasUseCase(repository: CategoriaRepository) = ListarCategoriasUseCase(repository)

    @Provides
    fun provideCrearCategoriaUseCase(repository: CategoriaRepository) = CrearCategoriaUseCase(repository)

    @Provides
    fun provideActualizarCategoriaUseCase(repository: CategoriaRepository) = ActualizarCategoriaUseCase(repository)

    @Provides
    fun provideEliminarCategoriaUseCase(repository: CategoriaRepository) = EliminarCategoriaUseCase(repository)

    @Provides
    fun provideObtenerReporteUseCase(repository: ReporteRepository) = ObtenerReporteUseCase(repository)
}
