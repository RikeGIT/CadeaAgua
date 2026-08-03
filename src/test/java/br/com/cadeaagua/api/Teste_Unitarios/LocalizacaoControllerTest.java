package br.com.cadeaagua.api.Teste_Unitarios;

import br.com.cadeaagua.api.controller.LocalizacaoController;
import br.com.cadeaagua.api.repository.BairroRepository;
import br.com.cadeaagua.api.repository.CronogramaRepository;
import br.com.cadeaagua.api.repository.LogradouroRepository;
import br.com.cadeaagua.api.service.StatusAbastecimentoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LocalizacaoControllerTest {

    @Mock
    private BairroRepository bairroRepository;

    @Mock
    private LogradouroRepository logradouroRepository;

    @Mock
    private CronogramaRepository cronogramaRepository;

    @Mock
    private StatusAbastecimentoService statusAbastecimentoService;

    @InjectMocks
    private LocalizacaoController controller;

    @Test
    void deveSolicitarNomeDaRuaQuandoTermoForApenasRua() {
        ResponseEntity<?> response = controller.pesquisarLogradouros(1, "Rua ");

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Informe o nome da rua, não apenas \"Rua\".", response.getBody());
        verifyNoInteractions(bairroRepository, logradouroRepository);
    }

    @Test
    void deveExigirBairroParaPesquisarRua() {
        ResponseEntity<?> response = controller.pesquisarLogradouros(null, "Rua do Sol");

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Informe o bairro da rua para pesquisar.", response.getBody());
        verifyNoInteractions(bairroRepository, logradouroRepository);
    }

    @Test
    void devePesquisarRuaSomenteNoBairroInformado() {
        when(bairroRepository.existsById(7)).thenReturn(true);
        when(logradouroRepository.buscarPorBairroIdENome(7, "Rua do Sol")).thenReturn(List.of());

        ResponseEntity<?> response = controller.pesquisarLogradouros(7, " Rua do Sol ");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(List.of(), response.getBody());
        verify(logradouroRepository).buscarPorBairroIdENome(7, "Rua do Sol");
    }
}
