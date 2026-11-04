package com.restaurante.config;

import com.restaurante.model.Categoria;
import com.restaurante.model.Produto;
import com.restaurante.model.Usuario;
import com.restaurante.repository.CategoriaRepository;
import com.restaurante.repository.ProdutoRepository;
import com.restaurante.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Dados iniciais: só roda quando o banco está vazio.
 * Para um cliente novo: troque o cardápio abaixo (ou apague e use INSERTs/CRUD admin no futuro).
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final CategoriaRepository categorias;
    private final ProdutoRepository produtos;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final String adminUser;
    private final String adminPassword;

    public DataSeeder(CategoriaRepository categorias, ProdutoRepository produtos, UsuarioRepository usuarios,
                      PasswordEncoder encoder,
                      @Value("${app.admin.username}") String adminUser,
                      @Value("${app.admin.password}") String adminPassword) {
        this.categorias = categorias;
        this.produtos = produtos;
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.adminUser = adminUser;
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarios.findByUsername(adminUser).isEmpty()) {
            usuarios.save(new Usuario(adminUser, encoder.encode(adminPassword), "ADMIN"));
            if ("123456".equals(adminPassword)) {
                log.warn("⚠ Admin criado com a senha padrão. Defina ADMIN_PASSWORD antes de ir para produção!");
            }
        }
        if (categorias.count() == 0) {
            semearCardapio();
        }
    }

    private void semearCardapio() {
        Categoria pizzas = categorias.save(new Categoria("Pizzas", "pizzas"));
        Categoria massas = categorias.save(new Categoria("Massas", "massas"));
        Categoria bebidas = categorias.save(new Categoria("Bebidas", "bebidas"));
        Categoria sobremesas = categorias.save(new Categoria("Sobremesas", "sobremesas"));

        produtos.save(new Produto("Margherita", "Molho de tomate, muçarela, manjericão fresco e azeite.", preco("39.90"), 50, pizzas));
        produtos.save(new Produto("Calabresa", "Calabresa fatiada, cebola e azeitonas.", preco("42.90"), 50, pizzas));
        produtos.save(new Produto("Frango com Catupiry", "Frango desfiado temperado e catupiry cremoso.", preco("44.90"), 50, pizzas));
        produtos.save(new Produto("Quatro Queijos", "Muçarela, provolone, parmesão e gorgonzola.", preco("46.90"), 50, pizzas));
        produtos.save(new Produto("Portuguesa", "Presunto, ovos, cebola, ervilha e azeitonas.", preco("45.90"), 50, pizzas));

        produtos.save(new Produto("Espaguete à Bolonhesa", "Massa al dente com molho de carne da casa.", preco("34.90"), 40, massas));
        produtos.save(new Produto("Lasanha da Casa", "Camadas de massa, presunto, queijo e molho branco.", preco("38.90"), 40, massas));
        produtos.save(new Produto("Fettuccine Alfredo", "Fettuccine em molho cremoso de queijo parmesão.", preco("36.90"), 40, massas));

        produtos.save(new Produto("Refrigerante 2L", "Diversos sabores.", preco("12.00"), 100, bebidas));
        produtos.save(new Produto("Suco Natural 1L", "Laranja, limão ou maracujá.", preco("14.00"), 60, bebidas));
        produtos.save(new Produto("Água Mineral", "Com ou sem gás.", preco("4.00"), 100, bebidas));

        produtos.save(new Produto("Pudim de Leite", "Receita tradicional com calda de caramelo.", preco("14.00"), 30, sobremesas));
        produtos.save(new Produto("Petit Gâteau", "Bolinho de chocolate quente com sorvete de creme.", preco("22.00"), 30, sobremesas));
    }

    private static BigDecimal preco(String valor) {
        return new BigDecimal(valor);
    }
}
