package com.equipamento.ms_equipamento.repository;

import com.equipamento.ms_equipamento.model.Bicicleta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository (O "Porteiro" do Banco)
 * Esta interface é mágica. Só por estender JpaRepository, o Spring Data JPA
 * nos dá de graça todos os métodos CRUD (save, findById, findAll, delete, etc.)
 * (Não precisa de import de Bicicleta pois está no mesmo package)
 */
@Repository
public interface BicicletaRepository extends JpaRepository<Bicicleta, Long> {
    // Podemos adicionar buscas customizadas aqui no futuro (ex: findByMarca)
}