package br.senai.organizows.service;

import br.senai.organizows.dto.MaterialRequestDTO;
import br.senai.organizows.enums.CategoriaMaterial;
import br.senai.organizows.enums.StatusMaterial;
import br.senai.organizows.model.Localizacao;
import br.senai.organizows.model.Material;
import br.senai.organizows.repository.LocalizacaoRepository;
import br.senai.organizows.repository.MaterialRepository;
import org.junit.jupiter.api.Test;
import br.senai.organizows.exception.CodigoMaterialDuplicadoException;
import br.senai.organizows.exception.ResourceNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MaterialCadastroTest {
    private final MaterialRepository materiais = mock(MaterialRepository.class);
    private final LocalizacaoRepository locais = mock(LocalizacaoRepository.class);
    private final MaterialService service = new MaterialService(materiais, locais);

    private MaterialRequestDTO pedidoValido() {
        return MaterialRequestDTO.builder()
                .codigo("  MAT-01  ").nome("Mouse").descricao("Mouse USB")
                .categoria(CategoriaMaterial.PERIFERICO).grupo("Periféricos").subgrupo("Entrada")
                .status(StatusMaterial.DISPONIVEL).localId(7L)
                .quantidadeDisponivel(8).quantidadeMinima(2)
                .caracteristicas("Óptico").modelo("M1").especificacoesTecnicas("1200 DPI")
                .build();
    }

    @Test
    void deveCadastrarMaterialValido() {
        Localizacao local = new Localizacao();
        local.setId(7L);
        when(locais.findById(7L)).thenReturn(Optional.of(local));
        when(materiais.save(any(Material.class))).thenAnswer(chamada -> chamada.getArgument(0));

        var resposta = service.criar(pedidoValido());

        verify(materiais).existsByCodigo("MAT-01");
        verify(locais).findById(7L);
        verify(materiais).save(any(Material.class));
        assertEquals("MAT-01", resposta.getCodigo());
        assertEquals("Mouse", resposta.getNome());
        assertEquals(7L, resposta.getLocalId());
        assertEquals(8, resposta.getQuantidadeDisponivel());
        assertEquals(2, resposta.getQuantidadeMinima());
        assertEquals("Óptico", resposta.getCaracteristicas());
        assertEquals("M1", resposta.getModelo());
        assertEquals("1200 DPI", resposta.getEspecificacoesTecnicas());
    }

    @Test
    void deveRejeitarCodigoDuplicado() {
        when(materiais.existsByCodigo("MAT-01")).thenReturn(true);

        assertThrows(CodigoMaterialDuplicadoException.class, () -> service.criar(pedidoValido()));

        verify(materiais).existsByCodigo("MAT-01");
        verify(materiais, never()).save(any());
    }

    @Test
    void deveRejeitarLocalizacaoInexistente() {
        when(locais.findById(7L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.criar(pedidoValido()));

        verify(locais).findById(7L);
        verify(materiais, never()).save(any());
    }
}
