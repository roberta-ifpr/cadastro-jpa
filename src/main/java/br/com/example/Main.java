package br.com.example;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class Main {
    public static void main(String[] args) {
       
        EntityManagerFactory emf = 
        Persistence.createEntityManagerFactory("meuPU");
        EntityManager em = emf.createEntityManager();

        //===========INSERT
        Documento documento = new Documento();
        documento.setEmissor("ssp");
        documento.setTipo("rg"); 
        Pessoa pessoa = new Pessoa();
        pessoa.setNome("Fulano de Tal");
        pessoa.setDocumento(documento);
        
        em.getTransaction().begin();
        em.persist(pessoa);
        em.getTransaction().commit();
        //===============LISTAR (JPQL) FROM NomeDaClasse
        List<Pessoa> pessoas = 
        em.createQuery("FROM Pessoa", 
                       Pessoa.class).getResultList();
        
        for (Pessoa p : pessoas) {
            System.out.println(p.getNome());
        }

        //=======================
        em.close();
        emf.close();

    }
}