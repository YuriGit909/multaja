export function formatarData(iso: string | null | undefined): string {
  if (!iso) {
    return '—';
  }
  const [ano, mes, dia] = iso.slice(0, 10).split('-');
  return ano && mes && dia ? `${dia}/${mes}/${ano}` : iso;
}

export function formatarDataHora(iso: string | null | undefined): string {
  if (!iso) {
    return '—';
  }
  const hora = iso.slice(11, 16);
  return hora ? `${formatarData(iso)} às ${hora}` : formatarData(iso);
}

export function hojeIso(agora: Date = new Date()): string {
  const mes = String(agora.getMonth() + 1).padStart(2, '0');
  const dia = String(agora.getDate()).padStart(2, '0');
  return `${agora.getFullYear()}-${mes}-${dia}`;
}

export function diasEntre(deIso: string, ateIso: string): number {
  const paraDia = (iso: string) => {
    const [ano, mes, dia] = iso.slice(0, 10).split('-').map(Number);
    return Date.UTC(ano, mes - 1, dia) / 86_400_000;
  };
  return Math.round(paraDia(ateIso) - paraDia(deIso));
}

export function quandoAcaba(prazoIso: string, hoje: string = hojeIso()): string {
  const dias = diasEntre(hoje, prazoIso);
  return dias === 0 ? 'hoje' : dias === 1 ? 'amanhã' : `em ${dias} dias`;
}
