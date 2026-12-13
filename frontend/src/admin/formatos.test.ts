import { describe, expect, it } from 'vitest';

import { diasEntre, formatarData, formatarDataHora, hojeIso, quandoAcaba } from './formatos';

describe('formatos', () => {
  it('formata datas ISO sem mudar o dia por causa do fuso', () => {
    expect(formatarData('2026-12-06')).toBe('06/12/2026');
    expect(formatarData('2026-12-06T23:59:00')).toBe('06/12/2026');
    expect(formatarData(null)).toBe('—');
  });

  it('formata data e hora', () => {
    expect(formatarDataHora('2026-12-06T10:15:00')).toBe('06/12/2026 às 10:15');
  });

  it('conta dias corridos até o prazo', () => {
    expect(diasEntre('2026-12-06', '2026-12-11')).toBe(5);
    expect(diasEntre('2026-12-12', '2026-12-11')).toBe(-1);
  });

  it('diz quando o prazo acaba', () => {
    expect(quandoAcaba('2026-12-11', '2026-12-11')).toBe('hoje');
    expect(quandoAcaba('2026-12-11', '2026-12-10')).toBe('amanhã');
    expect(quandoAcaba('2026-12-11', '2026-12-06')).toBe('em 5 dias');
  });

  it('monta a data de hoje no formato do input date', () => {
    expect(hojeIso(new Date(2026, 0, 5))).toBe('2026-01-05');
  });
});
