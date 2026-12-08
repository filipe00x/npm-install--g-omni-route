/*
 * Dados de exemplo para a pre-visualizacao do Meridiano.
 *
 * No relogio, quem preenche as complicacoes sao os provedores do sistema
 * (bateria, frequencia cardiaca, passos, nascer/por do sol). Aqui eles sao
 * simulados com valores e icones monocromaticos desenhados para o preview.
 */
(function (global) {
  "use strict";

  const svg = (corpo) =>
    "data:image/svg+xml;charset=utf-8," +
    encodeURIComponent(
      '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" width="96" height="96" fill="#fff">' + corpo + "</svg>"
    );

  const ICONES = {
    bateria: svg(
      '<path fill-rule="evenodd" d="M9.5 1.5h5v2h1.5a2 2 0 0 1 2 2v15a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2v-15a2 2 0 0 1 2-2h1.5zM8 5.5v15h8v-15z"/>' +
        '<rect x="9.5" y="9.5" width="5" height="9.5" rx=".6"/>'
    ),
    coracao: svg('<path d="M12 21.2 3.7 12.9a5.3 5.3 0 0 1 7.5-7.5l.8.8.8-.8a5.3 5.3 0 0 1 7.5 7.5z"/>'),
    passos: svg(
      '<ellipse cx="7.6" cy="6.6" rx="2.9" ry="4.4" transform="rotate(-10 7.6 6.6)"/>' +
        '<ellipse cx="8.4" cy="13.9" rx="2.1" ry="1.7"/>' +
        '<ellipse cx="16.4" cy="11.6" rx="2.9" ry="4.4" transform="rotate(10 16.4 11.6)"/>' +
        '<ellipse cx="15.6" cy="18.9" rx="2.1" ry="1.7"/>'
    ),
    por_do_sol: svg(
      '<path d="M5.2 17.5a6.8 6.8 0 0 1 13.6 0z"/>' +
        '<rect x="2" y="19" width="20" height="2" rx="1"/>' +
        '<rect x="11" y="3.5" width="2" height="4" rx="1"/>' +
        '<rect x="11" y="3.5" width="2" height="4" rx="1" transform="rotate(-45 12 15)"/>' +
        '<rect x="11" y="3.5" width="2" height="4" rx="1" transform="rotate(45 12 15)"/>'
    ),
  };

  /** Valores das complicacoes por slotId, no formato lido pelo renderizador. */
  function complicacoes(imagens) {
    return {
      1: { type: "RANGED_VALUE", RANGED_VALUE_VALUE: 76, RANGED_VALUE_MIN: 0, RANGED_VALUE_MAX: 100,
        TEXT: "76%", TITLE: null, MONOCHROMATIC_IMAGE: imagens.bateria },
      2: { type: "SHORT_TEXT", TEXT: "72", TITLE: null, MONOCHROMATIC_IMAGE: imagens.coracao },
      3: { type: "SHORT_TEXT", TEXT: "6.412", TITLE: null, MONOCHROMATIC_IMAGE: imagens.passos },
      4: { type: "SHORT_TEXT", TEXT: "18:42", TITLE: null, MONOCHROMATIC_IMAGE: imagens.por_do_sol },
    };
  }

  global.MeridianoExemplo = { ICONES, complicacoes };
})(window);
