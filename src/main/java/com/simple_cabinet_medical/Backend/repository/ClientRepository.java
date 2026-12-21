package com.simple_cabinet_medical.Backend.repository;

import com.simple_cabinet_medical.Backend.Projection.ClientProjection;
import com.simple_cabinet_medical.Backend.model.Client;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.data.rest.core.annotation.RestResource;
import org.springframework.security.access.prepost.PostFilter;
import org.springframework.security.access.prepost.PreAuthorize;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@RepositoryRestResource(excerptProjection = ClientProjection.class)
//@PreAuthorize("hasAnyAuthority('ADMIN')")
//@PostFilter("hasPermission(filterObject,'READ')")
public interface ClientRepository extends JpaRepository<Client, Long> {

    //@PreAuthorize("(#client.idClient == null ? hasPermission(#client,'WRITE') : hasPermission(#client,'UPDATE'))")
    Client save(Client client);

    boolean existsByEmail(String email);

    boolean existsByTelephone(String telephone);

    boolean existsByNomClient(String nomClient);

    boolean existsByNomClientEnArabe(String nomClient);

    boolean existsByAdresse(String add);

    //    @Override
//    @PostFilter("hasPermission(filterObject,'READ')")
//    @PreAuthorize("hasAnyAuthority('ADMIN', 'MEDECIN', 'REMPLACANT', 'SECRETAIRE','MEDECIN_PRINCIPAL')")
    Optional<Client> findById(Long aLong);

    Optional<Client> findByEmail(@NotBlank String email);

    @Override
    void deleteById(Long id);

    @Override
   // @PostFilter("hasPermission(filterObject,'READ')")
    //@PreAuthorize("hasAnyAuthority('ADMIN')")
    Page<Client> findAll(Pageable pageable);

    @Query("""
            SELECT c FROM Client c
            WHERE (CAST(:specialite AS string) IS NULL
                   OR LOWER(c.specialite) = LOWER(CAST(:specialite AS string)))
              AND (CAST(:ville AS string) IS NULL
                   OR LOWER(c.ville) = LOWER(CAST(:ville AS string)))
              AND (CAST(:pays AS string) IS NULL
                   OR LOWER(c.pays) = LOWER(CAST(:pays AS string)))
              AND (
                    CAST(:searchTerm AS string) IS NULL
                    OR LOWER(c.nomClient) LIKE LOWER(CONCAT('%', CAST(:searchTerm AS string), '%'))
                    OR c.idClient = :searchClientId
                  )
            """)
    List<Client> findAllForAdminTable(
            @Param("specialite") String specialite,
            @Param("ville") String ville,
            @Param("pays") String pays,
            @Param("searchTerm") String searchTerm,
            @Param("searchClientId") Long searchClientId
    );

    @Query("SELECT DISTINCT c.specialite FROM Client c WHERE c.specialite IS NOT NULL AND c.specialite <> '' ORDER BY c.specialite")
    List<String> findDistinctSpecialites();

    @Query("SELECT DISTINCT c.ville FROM Client c WHERE c.ville IS NOT NULL AND c.ville <> '' ORDER BY c.ville")
    List<String> findDistinctVilles();

    @Query("SELECT DISTINCT c.pays FROM Client c WHERE c.pays IS NOT NULL AND c.pays <> '' ORDER BY c.pays")
    List<String> findDistinctPays();

    //@PostFilter("hasPermission(filterObject,'READ')")
  //  @PreAuthorize("hasAnyAuthority('ADMIN')")
    @Query("""
    SELECT c FROM Client c
    WHERE c.idClient = :search
       OR LOWER(c.nomClient) LIKE LOWER(CONCAT('%', :search, '%'))
    """)
    @RestResource(path = "by-nom", rel = "by-nom")
    Page<Client> searchByIdOrNom(
            @Param("search") String search,
            Pageable pageable
    );

    // Admin dash ----------------------

    long countByIdClientNot(Long id);

    long countByDateCreationAfterAndIdClientNot(Date startDate, Long id);

    @Query("SELECT FUNCTION('MONTH', c.dateCreation), COUNT(c) " +
            "FROM Client c " +
            "WHERE FUNCTION('YEAR', c.dateCreation) = :year AND c.idClient <> :excludedId " +
            "GROUP BY FUNCTION('MONTH', c.dateCreation) " +
            "ORDER BY FUNCTION('MONTH', c.dateCreation) ASC")
    List<Object[]> countDoctorsPerMonthByYear(@Param("year") int year, @Param("excludedId") Long excludedId);

    @Query("SELECT c.dateCreation FROM Client c WHERE c.dateCreation IS NOT NULL AND c.idClient <> :excludedId")
    List<Date> findAllCreationDates(@Param("excludedId") Long excludedId);

    @Query("SELECT c.wilaya, c.pays, COUNT(c), SUM(SIZE(c.locals)) " +
            "FROM Client c " +
            "WHERE c.wilaya IS NOT NULL AND c.pays IS NOT NULL AND c.idClient <> :excludedId " +
            "GROUP BY c.wilaya, c.pays " +
            "ORDER BY COUNT(c) DESC")
    List<Object[]> getGeoStatistics(@Param("excludedId") Long excludedId);
}