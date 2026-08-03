package br.com.cadeaagua.api.Teste_Unitarios;

import br.com.cadeaagua.api.entity.Cronograma;
import br.com.cadeaagua.api.entity.RegiaoAbastecimento;
import br.com.cadeaagua.api.entity.Usuario;
import br.com.cadeaagua.api.service.EmailStatusBairroTemplate;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmailStatusBairroTemplateTest {

    @Test
    void deveMontarEmailComStatusECronograma() {
        Usuario morador = new Usuario();
        morador.setNome("Ana Silva");

        EmailStatusBairroTemplate.EmailStatusBairro email =
                EmailStatusBairroTemplate.criar(morador, cronograma("Centro", "Manutenção", "Rede principal"));

        assertTrue(email.texto().contains("Status atual: Manutenção"));
        assertTrue(email.texto().contains("de 02/06/2026 até 03/06/2026"));
        assertTrue(email.html().contains("CRONOGRAMA ATUAL"));
        assertTrue(email.html().contains("DETALHES DO AVISO"));
    }

    @Test
    void deveEscaparConteudoDinamicoNoHtml() {
        Usuario morador = new Usuario();
        morador.setNome("<b>Ana</b>");

        EmailStatusBairroTemplate.EmailStatusBairro email =
                EmailStatusBairroTemplate.criar(morador, cronograma("<script>alert(1)</script>", "Falta de água", "Rede <principal>"));

        assertTrue(email.html().contains("&lt;b&gt;Ana&lt;/b&gt;"));
        assertTrue(email.html().contains("&lt;script&gt;alert(1)&lt;/script&gt;"));
        assertTrue(email.html().contains("Rede &lt;principal&gt;"));
        assertFalse(email.html().contains("<script>alert(1)</script>"));
    }

    private Cronograma cronograma(String bairro, String status, String descricao) {
        RegiaoAbastecimento regiao = new RegiaoAbastecimento();
        regiao.setBairro(bairro);

        Cronograma cronograma = new Cronograma();
        cronograma.setRegiao(regiao);
        cronograma.setStatus_abastecimento(status);
        cronograma.setDescricao(descricao);
        cronograma.setData_inicio(LocalDate.of(2026, 6, 2));
        cronograma.setData_fim(LocalDate.of(2026, 6, 3));
        return cronograma;
    }
}
