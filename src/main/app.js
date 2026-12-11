const API = '/api/produtos';
const lista = document.getElementById('lista');
const aviso = document.getElementById('aviso');
const soBaixo = document.getElementById('so-baixo');
const msg = document.getElementById('msg');
let produtos = [];

function mostrar(texto, erro = false) {
  msg.textContent = texto;
  msg.className = 'msg' + (erro ? ' erro' : '');
  msg.hidden = false;
  setTimeout(() => (msg.hidden = true), 3000);
}

async function chamar(url, metodo = 'GET', corpo) {
  const resp = await fetch(url, {
    method: metodo,
    headers: { 'Content-Type': 'application/json' },
    body: corpo ? JSON.stringify(corpo) : undefined,
  });
  const dados = await resp.json();
  if (!resp.ok) throw new Error(dados.erro || 'Erro inesperado');
  return dados;
}

async function carregar() {
  try {
    produtos = await chamar(API);
    desenhar();
  } catch (e) {
    mostrar(e.message, true);
  }
}

function desenhar() {
  const baixos = produtos.filter(p => p.estoqueBaixo);
  aviso.hidden = baixos.length === 0;
  aviso.textContent = 'Estoque baixo: ' + baixos.map(p => p.nome).join(', ');

  const visiveis = soBaixo.checked ? baixos : produtos;
  lista.innerHTML = '';
  if (visiveis.length === 0) {
    lista.innerHTML = '<p class="vazio">Nenhum produto para mostrar.</p>';
    return;
  }

  for (const p of visiveis) {
    const div = document.createElement('div');
    div.className = 'item' + (p.estoqueBaixo ? ' baixo' : '');

    const topo = document.createElement('div');
    topo.className = 'linha';
    const nome = document.createElement('span');
    nome.className = 'nome';
    nome.textContent = `[${p.id}] ${p.nome}`; // textContent evita injeção de HTML
    topo.append(nome);
    if (p.estoqueBaixo) {
      const tag = document.createElement('span');
      tag.className = 'tag';
      tag.textContent = 'ESTOQUE BAIXO';
      topo.append(tag);
    }

    const det = document.createElement('div');
    det.className = 'detalhe';
    det.textContent = `R$ ${p.preco.toFixed(2).replace('.', ',')} | Qtd: ${p.quantidade} | Mínimo: ${p.estoqueMinimo}`;

    const acoes = document.createElement('div');
    acoes.className = 'acoes';
    const qtd = document.createElement('input');
    qtd.type = 'number'; qtd.min = 1; qtd.value = 1;
    const bEntrada = botao('Entrada', () => movimentar(p.id, 'entrada', qtd.value));
    const bVenda = botao('Vender', () => movimentar(p.id, 'venda', qtd.value));
    const bRemover = botao('Remover', () => remover(p), 'sec');
    acoes.append(qtd, bEntrada, bVenda, bRemover);

    div.append(topo, det, acoes);
    lista.append(div);
  }
}

function botao(texto, fn, classe = '') {
  const b = document.createElement('button');
  b.textContent = texto;
  b.className = classe;
  b.onclick = fn;
  return b;
}

async function movimentar(id, acao, qtd) {
  try {
    await chamar(`${API}/${id}/${acao}`, 'POST', { quantidade: Number(qtd) });
    mostrar(acao === 'venda' ? 'Venda registrada!' : 'Estoque atualizado!');
    carregar();
  } catch (e) {
    mostrar(e.message, true);
  }
}

async function remover(p) {
  if (!confirm(`Remover "${p.nome}"?`)) return;
  try {
    await chamar(`${API}/${p.id}`, 'DELETE');
    mostrar('Produto removido.');
    carregar();
  } catch (e) {
    mostrar(e.message, true);
  }
}

document.getElementById('form-produto').addEventListener('submit', async ev => {
  ev.preventDefault();
  try {
    await chamar(API, 'POST', {
      nome: document.getElementById('nome').value,
      preco: Number(document.getElementById('preco').value),
      quantidade: Number(document.getElementById('quantidade').value),
      estoqueMinimo: Number(document.getElementById('minimo').value),
    });
    ev.target.reset();
    mostrar('Produto cadastrado!');
    carregar();
  } catch (e) {
    mostrar(e.message, true);
  }
});

soBaixo.addEventListener('change', desenhar);
carregar();
