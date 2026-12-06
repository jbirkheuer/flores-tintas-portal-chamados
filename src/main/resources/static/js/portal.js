(function () {
    const CHAVE_CONTRASTE = 'florestintas_alto_contraste';
    const btnContraste = document.getElementById('btnAltoContraste');

    function aplicarAltoContraste(ativo) {
        document.body.classList.toggle('alto-contraste', ativo);
        if (btnContraste) {
            btnContraste.setAttribute('aria-pressed', String(ativo));
            btnContraste.textContent = ativo ? 'Contraste: Ligado' : 'Alto contraste';
        }
    }

    window.alternarAltoContraste = function () {
        const proximoEstado = !document.body.classList.contains('alto-contraste');
        localStorage.setItem(CHAVE_CONTRASTE, String(proximoEstado));
        aplicarAltoContraste(proximoEstado);
    };

    aplicarAltoContraste(localStorage.getItem(CHAVE_CONTRASTE) === 'true');

    if (btnContraste) {
        btnContraste.addEventListener('click', function () {
            window.alternarAltoContraste();
        });
    }

    const selectCategoria = document.getElementById('categoria');
    const campoOutros = document.getElementById('campoModalidadeOutros');
    const inputOutros = document.getElementById('modalidadeOutros');

    if (selectCategoria && campoOutros && inputOutros) {
        function atualizarCampoOutros() {
            const isOutros = selectCategoria.value === 'OUTROS';
            campoOutros.hidden = !isOutros;
            inputOutros.required = isOutros;
            if (!isOutros) {
                inputOutros.value = '';
            }
        }

        selectCategoria.addEventListener('change', atualizarCampoOutros);
        atualizarCampoOutros();
    }

    // Validação prévia dos arquivos de evidência (multipart/form-data)
    const inputArquivo = document.getElementById('arquivoEvidencia');
    const feedbackArquivo = document.getElementById('feedbackArquivoEvidencia');
    const inputReferencia = document.getElementById('referenciaEvidencia');
    const TAMANHO_MAX_BYTES = 5 * 1024 * 1024; // 5 MB por arquivo
    const EXTENSOES_PERMITIDAS = ['png', 'jpg', 'jpeg', 'webp', 'pdf'];

    if (inputArquivo && feedbackArquivo) {
        inputArquivo.addEventListener('change', function () {
            feedbackArquivo.textContent = '';
            feedbackArquivo.classList.remove('erro-campo');

            const arquivos = Array.from(inputArquivo.files || []);
            if (arquivos.length === 0) {
                return;
            }

            let totalBytes = 0;
            const nomesValidos = [];

            for (const arquivo of arquivos) {
                const partesNome = arquivo.name.split('.');
                const extensao = partesNome.length > 1 ? partesNome.pop().toLowerCase() : '';

                if (!EXTENSOES_PERMITIDAS.includes(extensao)) {
                    inputArquivo.value = '';
                    feedbackArquivo.textContent = 'Formato não suportado em "' + arquivo.name + '". Use PNG, JPG, JPEG, WEBP ou PDF.';
                    feedbackArquivo.classList.add('erro-campo');
                    return;
                }

                if (arquivo.size > TAMANHO_MAX_BYTES) {
                    inputArquivo.value = '';
                    feedbackArquivo.textContent = 'O arquivo "' + arquivo.name + '" excede o limite de 5 MB.';
                    feedbackArquivo.classList.add('erro-campo');
                    return;
                }

                totalBytes += arquivo.size;
                nomesValidos.push(arquivo.name);
            }

            if (inputReferencia && !inputReferencia.value.trim()) {
                inputReferencia.value = nomesValidos.join(', ');
            }

            const tamanhoKb = Math.max(1, Math.round(totalBytes / 1024));
            if (arquivos.length === 1) {
                feedbackArquivo.textContent = 'Selecionado: ' + nomesValidos[0] + ' (' + tamanhoKb + ' KB)';
            } else {
                feedbackArquivo.textContent = arquivos.length + ' arquivos selecionados (' + tamanhoKb + ' KB no total)';
            }
        });
    }

    const mainContainer = document.querySelector('main[data-usuario]');
    const linhas = Array.from(document.querySelectorAll('#corpoTabelaChamados tr.linha-chamado'));

    const usuario = mainContainer ? (mainContainer.dataset.usuario || 'anonimo') : 'anonimo';
    const perfil = mainContainer ? (mainContainer.dataset.perfil || 'LOJA') : 'LOJA';
    const unidade = mainContainer ? (mainContainer.dataset.unidade || '') : '';

    const itensChamados = linhas.map(function (tr) {
        const id = tr.dataset.id || '';
        const loja = tr.dataset.loja || '';
        const categoria = tr.dataset.categoria || '';
        const status = tr.dataset.status || '';
        const statusCode = tr.dataset.statusCode || '';
        const titulo = tr.dataset.titulo || '';
        const textoBusca = [
            '#' + id,
            id,
            'loja ' + loja,
            loja,
            categoria,
            status,
            titulo
        ].join(' ').toLowerCase();

        return {
            tr: tr,
            id: id,
            loja: loja,
            categoria: categoria,
            status: status,
            statusCode: statusCode,
            titulo: titulo,
            textoBusca: textoBusca
        };
    });

    // Notificações de mudança de status
    const chaveStatusSalvos = 'florestintas_status_vistos_' + usuario + '_' + unidade;
    const boxNotificacao = document.getElementById('notificacoesStatus');
    const resumoNotificacao = document.getElementById('notificacaoResumo');
    const listaNotificacao = document.getElementById('notificacaoLista');
    const btnMarcarLidas = document.getElementById('btnMarcarLidas');

    function lerMapaStatus() {
        try {
            const raw = localStorage.getItem(chaveStatusSalvos);
            return raw ? JSON.parse(raw) : {};
        } catch (e) {
            return {};
        }
    }

    function salvarMapaStatus(mapa) {
        try {
            localStorage.setItem(chaveStatusSalvos, JSON.stringify(mapa));
        } catch (e) {
            // Ignora falhas de armazenamento indisponível
        }
    }

    const mapaAnterior = lerMapaStatus();
    const mapaAtual = {};
    const alteracoesPendentes = [];

    itensChamados.forEach(function (item) {
        if (!item.id) return;
        mapaAtual[item.id] = item.status;

        const statusAnterior = mapaAnterior[item.id];
        if (statusAnterior && statusAnterior !== item.status) {
            alteracoesPendentes.push({
                id: item.id,
                loja: item.loja,
                anterior: statusAnterior,
                atual: item.status,
                titulo: item.titulo
            });
            item.tr.classList.add('chamado-atualizado');
        }
    });

    function renderizarNotificacoes() {
        if (!boxNotificacao || !resumoNotificacao || !listaNotificacao) return;

        listaNotificacao.innerHTML = '';

        if (alteracoesPendentes.length === 0) {
            boxNotificacao.hidden = true;
            return;
        }

        const escopoTexto = perfil === 'LOJA'
            ? 'Novas mudanças de status nos chamados da sua unidade:'
            : 'Mudanças de status detectadas na fila desde a última conferência:';

        resumoNotificacao.textContent = escopoTexto;

        alteracoesPendentes.forEach(function (alt) {
            const li = document.createElement('li');
            li.textContent = '#' + alt.id + ' (Loja ' + alt.loja + ') — ' + alt.titulo + ': ' + alt.anterior + ' -> ' + alt.atual;
            listaNotificacao.appendChild(li);
        });

        boxNotificacao.hidden = false;
    }

    renderizarNotificacoes();

    if (btnMarcarLidas) {
        btnMarcarLidas.addEventListener('click', function () {
            salvarMapaStatus(mapaAtual);
            alteracoesPendentes.length = 0;
            itensChamados.forEach(function (item) {
                item.tr.classList.remove('chamado-atualizado');
            });
            renderizarNotificacoes();
        });
    }

    // Busca rápida + Indicadores por loja / categoria
    const inputBusca = document.getElementById('buscaRapida');
    const btnLimparBusca = document.getElementById('btnLimparBusca');
    const msgSemResultados = document.getElementById('mensagemSemResultados');
    const indTotal = document.getElementById('indTotal');
    const indAtivos = document.getElementById('indAtivos');
    const indConcluidos = document.getElementById('indConcluidos');
    const indEscopoRotulo = document.getElementById('indEscopoRotulo');
    const indEscopoDetalhe = document.getElementById('indEscopoDetalhe');

    function atualizarIndicadores(visiveis) {
        const total = visiveis.length;
        const concluidos = visiveis.filter(function (item) {
            return item.statusCode === 'CONCLUIDO';
        }).length;
        const ativos = total - concluidos;

        if (indTotal) indTotal.textContent = String(total);
        if (indAtivos) indAtivos.textContent = String(ativos);
        if (indConcluidos) indConcluidos.textContent = String(concluidos);

        if (!indEscopoRotulo || !indEscopoDetalhe) return;

        if (total === 0) {
            indEscopoRotulo.textContent = 'Loja / Categoria';
            indEscopoDetalhe.textContent = 'Sem registros';
            return;
        }

        const contagemLojas = {};
        const contagemCategorias = {};

        visiveis.forEach(function (item) {
            if (item.loja) {
                contagemLojas[item.loja] = (contagemLojas[item.loja] || 0) + 1;
            }
            if (item.categoria) {
                contagemCategorias[item.categoria] = (contagemCategorias[item.categoria] || 0) + 1;
            }
        });

        const lojasUnicas = Object.keys(contagemLojas);
        const categoriasUnicas = Object.keys(contagemCategorias);

        if (lojasUnicas.length === 1 && categoriasUnicas.length === 1) {
            indEscopoRotulo.textContent = 'Loja ' + lojasUnicas[0];
            indEscopoDetalhe.textContent = categoriasUnicas[0] + ' (' + total + ')';
        } else if (lojasUnicas.length === 1) {
            indEscopoRotulo.textContent = 'Unidade ativa';
            indEscopoDetalhe.textContent = 'Loja ' + lojasUnicas[0] + ' • ' + categoriasUnicas.length + ' cat.';
        } else if (categoriasUnicas.length === 1) {
            indEscopoRotulo.textContent = 'Categoria ativa';
            indEscopoDetalhe.textContent = categoriasUnicas[0] + ' • ' + lojasUnicas.length + ' lojas';
        } else {
            indEscopoRotulo.textContent = 'Cobertura visível';
            indEscopoDetalhe.textContent = lojasUnicas.length + ' lojas • ' + categoriasUnicas.length + ' cat.';
        }
    }

    function aplicarBuscaRapida() {
        const termo = inputBusca ? inputBusca.value.trim().toLowerCase() : '';
        const visiveis = [];

        itensChamados.forEach(function (item) {
            const corresponde = !termo || item.textoBusca.indexOf(termo) !== -1;
            item.tr.hidden = !corresponde;
            if (corresponde) {
                visiveis.push(item);
            }
        });

        if (msgSemResultados) {
            msgSemResultados.hidden = visiveis.length > 0;
        }

        atualizarIndicadores(visiveis);
    }

    if (inputBusca) {
        inputBusca.addEventListener('input', aplicarBuscaRapida);
    }

    if (btnLimparBusca && inputBusca) {
        btnLimparBusca.addEventListener('click', function () {
            inputBusca.value = '';
            aplicarBuscaRapida();
            inputBusca.focus();
        });
    }

    aplicarBuscaRapida();
})();