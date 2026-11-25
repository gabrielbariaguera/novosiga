function normalizarTextoBusca(texto) {
    return String(texto || "")
        .normalize("NFD")
        .replace(/[\u0300-\u036f]/g, "")
        .toLowerCase()
        .trim();
}

document.addEventListener("DOMContentLoaded", () => {
    const path = window.location.pathname;
    document.querySelectorAll(".rail nav a").forEach((link) => {
        const href = link.getAttribute("href");
        if (!href) {
            return;
        }
        if (href === "/novosiga" && (path === "/" || path === "/novosiga" || path === "/novosiga/")) {
            link.classList.add("is-active");
        } else if (href !== "/novosiga" && path.startsWith(href.replace(/\/listar$/, ""))) {
            link.classList.add("is-active");
        }
    });

    const toggle = () => document.body.classList.toggle("rail-open");
    document.querySelectorAll("[data-rail-toggle]").forEach((el) => {
        el.addEventListener("click", toggle);
    });

    const photoInput = document.querySelector("[data-photo-input]");
    if (photoInput) {
        const preview = document.getElementById("fotoPreview");
        const placeholder = document.querySelector(".photo-placeholder");
        photoInput.addEventListener("change", () => {
            const file = photoInput.files && photoInput.files[0];
            if (!file || !file.type.startsWith("image/") || !preview) {
                return;
            }
            if (preview.dataset.objectUrl) {
                URL.revokeObjectURL(preview.dataset.objectUrl);
            }
            const objectUrl = URL.createObjectURL(file);
            preview.dataset.objectUrl = objectUrl;
            preview.src = objectUrl;
            preview.classList.remove("is-empty");
            if (placeholder) {
                placeholder.classList.add("is-hidden");
            }
        });
    }

    // Atalho global Ctrl+K para focar na busca
    document.addEventListener("keydown", (event) => {
        if ((event.ctrlKey || event.metaKey) && event.key.toLowerCase() === "k") {
            event.preventDefault();
            const campoBusca =
                document.querySelector(".topbar-search input[type='search']") ||
                document.querySelector("[data-table-filter]") ||
                document.querySelector("[data-global-search-input]");
            if (campoBusca) {
                campoBusca.focus();
                campoBusca.select();
            }
        }
    });

    // Filtro instantâneo nas tabelas (Encontrabilidade)
    document.querySelectorAll("[data-table-filter]").forEach((input) => {
        const seletorTabela = input.getAttribute("data-table-filter");
        const tabela = seletorTabela ? document.querySelector(seletorTabela) : null;
        if (!tabela) {
            return;
        }
        const tbody = tabela.querySelector("tbody");
        if (!tbody) {
            return;
        }
        const contador = document.querySelector('[data-filter-count="' + seletorTabela + '"]');
        const numColunas = tabela.querySelectorAll("thead th").length || 6;

        const aplicarFiltro = () => {
            const termo = normalizarTextoBusca(input.value);
            const linhas = Array.from(tbody.querySelectorAll("tr[data-filter-row]"));
            if (linhas.length === 0) {
                return;
            }

            let visiveis = 0;
            linhas.forEach((tr) => {
                const conteudo = normalizarTextoBusca(tr.textContent);
                const corresponde = !termo || conteudo.includes(termo);
                tr.hidden = !corresponde;
                if (corresponde) {
                    visiveis++;
                }
            });

            let linhaSemResultado = tbody.querySelector("tr.filter-empty-row");
            if (visiveis === 0) {
                if (!linhaSemResultado) {
                    linhaSemResultado = document.createElement("tr");
                    linhaSemResultado.className = "filter-empty-row";
                    linhaSemResultado.innerHTML =
                        '<td class="empty" colspan="' +
                        numColunas +
                        '"><i class="ph ph-magnifying-glass"></i>Nenhum registro encontrado para o filtro digitado.</td>';
                    tbody.appendChild(linhaSemResultado);
                }
            } else if (linhaSemResultado) {
                linhaSemResultado.remove();
            }

            if (contador) {
                contador.innerHTML =
                    "Exibindo <strong>" + visiveis + "</strong> de " + linhas.length + " registro(s)";
            }
        };

        input.addEventListener("input", aplicarFiltro);
    });

    // Ordenação interativa nas colunas das tabelas (Encontrabilidade)
    document.querySelectorAll("table[data-sortable-table]").forEach((tabela) => {
        const headers = Array.from(tabela.querySelectorAll("thead th"));
        const tbody = tabela.querySelector("tbody");
        if (!tbody) {
            return;
        }

        headers.forEach((th, colIndex) => {
            const tipoSort = th.getAttribute("data-sort");
            if (!tipoSort) {
                return;
            }
            th.classList.add("is-sortable");
            th.title = "Clique para ordenar por esta coluna";

            th.addEventListener("click", () => {
                const linhas = Array.from(tbody.querySelectorAll("tr[data-filter-row]"));
                if (linhas.length <= 1) {
                    return;
                }

                const direcaoAtual = th.getAttribute("data-sort-dir") === "asc" ? "desc" : "asc";
                headers.forEach((h) => h.removeAttribute("data-sort-dir"));
                th.setAttribute("data-sort-dir", direcaoAtual);

                const multiplicador = direcaoAtual === "asc" ? 1 : -1;

                linhas.sort((a, b) => {
                    const celA = a.children[colIndex];
                    const celB = b.children[colIndex];
                    const brutoA = (celA && (celA.getAttribute("data-sort-value") || celA.textContent)) || "";
                    const brutoB = (celB && (celB.getAttribute("data-sort-value") || celB.textContent)) || "";

                    if (tipoSort === "number" || tipoSort === "currency") {
                        const numA = parseFloat(
                            String(brutoA)
                                .replace(/[^\d,.-]/g, "")
                                .replace(/\.(?=\d{3})/g, "")
                                .replace(",", ".")
                        ) || 0;
                        const numB = parseFloat(
                            String(brutoB)
                                .replace(/[^\d,.-]/g, "")
                                .replace(/\.(?=\d{3})/g, "")
                                .replace(",", ".")
                        ) || 0;
                        return (numA - numB) * multiplicador;
                    }

                    return (
                        normalizarTextoBusca(brutoA).localeCompare(normalizarTextoBusca(brutoB), "pt-BR") *
                        multiplicador
                    );
                });

                linhas.forEach((linha) => tbody.appendChild(linha));
            });
        });
    });
});

function parsePrecoItem(valor) {
    return Number(String(valor || "0").replace(",", "."));
}

function formatarMoedaItem(valor) {
    return Number(valor || 0).toLocaleString("pt-BR", { style: "currency", currency: "BRL" });
}

function linhasPedido() {
    const tabela = document.getElementById("tabelaItensPedido");
    if (!tabela) {
        return [];
    }
    return Array.from(tabela.querySelectorAll("tr.item-linha"));
}

function garantirLinhaVaziaPedido() {
    const tabela = document.getElementById("tabelaItensPedido");
    if (!tabela) {
        return;
    }
    let vazio = tabela.querySelector("tr.item-vazio");
    if (linhasPedido().length === 0) {
        if (!vazio) {
            vazio = document.createElement("tr");
            vazio.className = "item-vazio";
            vazio.innerHTML = '<td class="empty" colspan="5">Nenhum item adicionado.</td>';
            tabela.appendChild(vazio);
        }
    } else if (vazio) {
        vazio.remove();
    }
}

function sincronizarPedido() {
    const tabela = document.getElementById("tabelaItensPedido");
    const camposItens = document.getElementById("camposItens");
    const totalEl = document.getElementById("totalPedido");
    if (!tabela || !camposItens || !totalEl) {
        return;
    }
    camposItens.innerHTML = "";
    let total = 0;
    linhasPedido().forEach((linha, index) => {
        const idItem = (linha.querySelector(".item-id") && linha.querySelector(".item-id").value) || "";
        const idProduto = linha.querySelector(".item-produto").value;
        const qtdInput = linha.querySelector(".item-quantidade");
        let quantidade = Number(qtdInput.value);
        if (!quantidade || quantidade < 1) {
            quantidade = 1;
            qtdInput.value = "1";
        }
        const preco = parsePrecoItem(linha.querySelector(".item-preco").value);
        const subtotal = quantidade * preco;
        total += subtotal;
        linha.querySelector(".item-subtotal").textContent = formatarMoedaItem(subtotal);

        const bloco = document.createElement("div");
        const campoIdItem = idItem
            ? '<input type="hidden" name="itens[' + index + '].idItem" value="' + idItem + '">'
            : "";
        bloco.innerHTML =
            campoIdItem +
            '<input type="hidden" name="itens[' + index + '].produto.idProduto" value="' + idProduto + '">' +
            '<input type="hidden" name="itens[' + index + '].quantidade" value="' + quantidade + '">';
        camposItens.appendChild(bloco);
    });
    totalEl.textContent = formatarMoedaItem(total);
    garantirLinhaVaziaPedido();
}

function adicionarItemPedido() {
    const produtoSelect = document.getElementById("produtoItem");
    const quantidadeInput = document.getElementById("quantidadeItem");
    const tabela = document.getElementById("tabelaItensPedido");
    const aviso = document.getElementById("itemAviso");
    if (!produtoSelect || !quantidadeInput || !tabela) {
        return false;
    }

    const option = produtoSelect.options[produtoSelect.selectedIndex];
    const idProduto = produtoSelect.value;
    const quantidade = Number(quantidadeInput.value);
    const preco = parsePrecoItem(option ? option.getAttribute("data-preco") : 0);
    const nome = option ? (option.getAttribute("data-nome") || option.textContent) : "";
    const temFoto = option && option.getAttribute("data-tem-foto") === "true";
    const foto = temFoto ? "/produtos/foto/" + idProduto : "";

    if (!idProduto) {
        if (aviso) {
            aviso.hidden = false;
        }
        produtoSelect.focus();
        return false;
    }
    if (aviso) {
        aviso.hidden = true;
    }
    if (!quantidade || quantidade < 1) {
        quantidadeInput.focus();
        return false;
    }

    const existente = linhasPedido().find(function (linha) {
        return linha.querySelector(".item-produto").value === String(idProduto);
    });
    if (existente) {
        const qtdInput = existente.querySelector(".item-quantidade");
        qtdInput.value = Number(qtdInput.value) + Number(quantidade);
        sincronizarPedido();
        produtoSelect.value = "";
        quantidadeInput.value = "1";
        return false;
    }

    const fotoHtml = foto
        ? '<img class="avatar" src="' + foto + '" alt="Foto do produto">'
        : '<i class="ph ph-image"></i>';
    const tr = document.createElement("tr");
    tr.className = "item-linha";
    tr.innerHTML =
        '<td class="item-foto-celula">' + fotoHtml + "</td>" +
        '<td class="item-nome"></td>' +
        "<td>" +
        '<div class="qty-stepper">' +
        '<button type="button" class="qty-btn" data-qty-minus title="Diminuir quantidade"><i class="ph ph-minus"></i></button>' +
        '<input type="number" min="1" class="item-quantidade item-qtd-input" value="' + quantidade + '">' +
        '<button type="button" class="qty-btn" data-qty-plus title="Aumentar quantidade"><i class="ph ph-plus"></i></button>' +
        "</div>" +
        "</td>" +
        '<td class="item-subtotal"></td>' +
        "<td>" +
        '<button class="btn btn-sm btn-danger" type="button" data-remove-item><i class="ph ph-trash"></i> Excluir</button>' +
        '<input type="hidden" class="item-id" value="">' +
        '<input type="hidden" class="item-produto" value="' + idProduto + '">' +
        '<input type="hidden" class="item-preco" value="' + preco + '">' +
        "</td>";
    tr.querySelector(".item-nome").textContent = nome;
    tabela.appendChild(tr);
    sincronizarPedido();
    produtoSelect.value = "";
    quantidadeInput.value = "1";
    return false;
}

document.addEventListener("DOMContentLoaded", () => {
    const formPedido = document.getElementById("formPedido");
    const tabela = document.getElementById("tabelaItensPedido");
    if (!formPedido || !tabela) {
        return;
    }

    tabela.addEventListener("click", (event) => {
        const botaoMenos = event.target.closest("[data-qty-minus]");
        if (botaoMenos) {
            const linha = botaoMenos.closest("tr.item-linha");
            const input = linha && linha.querySelector(".item-quantidade");
            if (input) {
                const atual = Number(input.value) || 1;
                input.value = String(Math.max(1, atual - 1));
                sincronizarPedido();
            }
            return;
        }

        const botaoMais = event.target.closest("[data-qty-plus]");
        if (botaoMais) {
            const linha = botaoMais.closest("tr.item-linha");
            const input = linha && linha.querySelector(".item-quantidade");
            if (input) {
                const atual = Number(input.value) || 1;
                input.value = String(atual + 1);
                sincronizarPedido();
            }
            return;
        }

        const botao = event.target.closest("[data-remove-item]");
        if (!botao) {
            return;
        }
        const linha = botao.closest("tr.item-linha");
        if (linha) {
            linha.remove();
        }
        sincronizarPedido();
    });

    tabela.addEventListener("input", (event) => {
        if (!event.target.classList.contains("item-quantidade")) {
            return;
        }
        sincronizarPedido();
    });

    formPedido.addEventListener("submit", (event) => {
        sincronizarPedido();
        if (linhasPedido().length === 0) {
            event.preventDefault();
            garantirLinhaVaziaPedido();
            const aviso = document.getElementById("itemAviso");
            if (aviso) {
                aviso.hidden = false;
                aviso.textContent = "Adicione pelo menos um item ao pedido.";
            }
        }
    });

    sincronizarPedido();
});
