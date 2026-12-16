package br.senai.organizows.service;

import br.senai.organizows.dto.MaterialRequestDTO;
import br.senai.organizows.enums.CategoriaMaterial;
import br.senai.organizows.enums.StatusMaterial;
import br.senai.organizows.model.Localizacao;
import br.senai.organizows.model.Material;
import br.senai.organizows.repository.LocalizacaoRepository;
import br.senai.organizows.repository.MaterialRepository;
import org.junit.jupiter.api.Test;
import br.senai.organizows.exception.HierarquiaInvalidaException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MaterialClassificacaoTest {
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

    private void simularCadastro() {
        when(locais.findById(7L)).thenReturn(Optional.of(new Localizacao()));
        when(materiais.save(any(Material.class))).thenAnswer(chamada -> chamada.getArgument(0));
    }

    @ParameterizedTest
    @EnumSource(CategoriaMaterial.class)
    void deveAceitarGrupoDaCategoria(CategoriaMaterial categoria) {
        var pedido = pedidoValido();
        pedido.setCategoria(categoria);
        pedido.setGrupo(categoria.getGrupo());
        pedido.setSubgrupo(categoria.getSubgrupos().getFirst());
        simularCadastro();

        var resposta = service.criar(pedido);

        assertEquals(categoria, resposta.getCategoria());
        assertEquals(pedido.getGrupo(), resposta.getGrupo());
        assertEquals(pedido.getSubgrupo(), resposta.getSubgrupo());
        verify(materiais).save(any(Material.class));
    }

    @Test
    void deveRejeitarGrupoDeOutraCategoria() {
        var pedido = pedidoValido();
        pedido.setGrupo(CategoriaMaterial.CABO.getGrupo());

        assertThrows(HierarquiaInvalidaException.class, () -> service.criar(pedido));

        verify(materiais, never()).save(any());
    }

    @Test
    void deveRejeitarSubgrupoInvalido() {
        var pedido = pedidoValido();
        pedido.setSubgrupo("Rede");

        assertThrows(HierarquiaInvalidaException.class, () -> service.criar(pedido));

        verify(materiais, never()).save(any());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void deveAceitarSubgrupoOpcional(String subgrupo) {
        var pedido = pedidoValido();
        pedido.setSubgrupo(subgrupo);
        simularCadastro();

        var resposta = service.criar(pedido);

        assertNull(resposta.getSubgrupo());
        verify(materiais).save(any(Material.class));
    }
}
