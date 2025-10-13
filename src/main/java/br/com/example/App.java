package br.com.example;

import jakarta.persistence.*;
import java.util.*;

public class App {
    public static void main(String[] args) {
        EntityManagerFactory emf =
                Persistence.createEntityManagerFactory("meuPU");
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();

            // === 1) Criar e persistir Projetos primeiro (sem cascade a partir de Pessoa)
            Projeto p1 = new Projeto();
            p1.setNome("Portal Acadêmico");

            Projeto p2 = new Projeto();
            p2.setNome("App Biblioteca");

            Projeto p3 = new Projeto();
            p3.setNome("Sistema Financeiro");

            em.persist(p1);
            em.persist(p2);
            em.persist(p3);

            // === 2) Criar Pessoas com Documento e associar a múltiplos Projetos
            Pessoa ana = novaPessoaComDoc("Ana Silva", "ssp", "rg");
            // Ana participa de p1 e p2
            ana.getProjetos().add(p1);
            ana.getProjetos().add(p2);

            Pessoa bruno = novaPessoaComDoc("Bruno Souza", "ssp", "rg");
            // Bruno participa de p2 e p3
            bruno.getProjetos().add(p2);
            bruno.getProjetos().add(p3);

            Pessoa carla = novaPessoaComDoc("Carla Lima", "ssp", "rg");
            // Carla participa de p1 e p3
            carla.getProjetos().add(p1);
            carla.getProjetos().add(p3);

            // Persistir Pessoas (como Pessoa é o lado dono do ManyToMany, a tabela de junção será preenchida)
            em.persist(ana);
            em.persist(bruno);
            em.persist(carla);

            em.getTransaction().commit();

            // === 3) LISTAR (com JOIN FETCH para ver os projetos juntos)
            System.out.println("\n--- Pessoas e seus Projetos ---");
            List<Pessoa> pessoas = em.createQuery(
                    "SELECT DISTINCT pe FROM Pessoa pe " +
                    "LEFT JOIN FETCH pe.projetos " +
                    "ORDER BY pe.nome", Pessoa.class)
                .getResultList();

            for (Pessoa pe : pessoas) {
                String nomesProjetos = pe.getProjetos().stream()
                        .map(Projeto::getNome)
                        .sorted()
                        .reduce((a, b) -> a + ", " + b)
                        .orElse("(sem projetos)");
                System.out.println(pe.getNome() + " -> " + nomesProjetos);
            }

        } catch (Exception e) {
            e.printStackTrace();
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
        } finally {
            em.close();
            emf.close();
        }
    }

    // Helper para montar Pessoa + Documento rapidamente
    private static Pessoa novaPessoaComDoc(String nome, String emissor, String tipo) {
        Documento doc = new Documento();
        doc.setEmissor(emissor);
        doc.setTipo(tipo);

        Pessoa pessoa = new Pessoa();
        pessoa.setNome(nome);
        pessoa.setDocumento(doc);
        return pessoa;
    }
}


