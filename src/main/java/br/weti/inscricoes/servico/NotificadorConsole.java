package br.weti.inscricoes.servico;

import br.weti.inscricoes.dominio.Atividade;
import br.weti.inscricoes.dominio.Inscricao;
import br.weti.inscricoes.dominio.Participante;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.format.DateTimeFormatter;

@Service
public class NotificadorConsole implements Notificador {

    @Override
    public void confirmacao(Inscricao inscricao) {
        Participante p = inscricao.getParticipante();
        Atividade a = inscricao.getAtividade();
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");
        double carga = a.getTipo().cargaHoraria(Duration.between(a.getInicio(), a.getFim()));
        String corpo = "Olá, " + p.getNome() + "!\n"
                + "Sua inscrição em \"" + a.getTitulo() + "\" foi confirmada.\n"
                + "Início: " + a.getInicio().format(f) + "\n"
                + "Carga horária: " + carga + "h\n"
                + "Equipe wETI";
        System.out.println("[EMAIL para " + p.getEmail() + "]\n" + corpo);
    }

    @Override
    public void listaEspera(Inscricao inscricao, int posicaoNaFila) {
        Participante p = inscricao.getParticipante();
        Atividade a = inscricao.getAtividade();
        System.out.println("[EMAIL para " + p.getEmail() + "]\n"
                + "Olá, " + p.getNome() + "!\n"
                + "A atividade \"" + a.getTitulo() + "\" está lotada. "
                + "Você está na lista de espera na posição " + posicaoNaFila + ".\n"
                + "Equipe wETI");
    }

    @Override
    public void cancelamento(Inscricao inscricao) {
        System.out.println("[EMAIL para " + inscricao.getParticipante().getEmail() + "]\n"
                + "Sua inscrição em \"" + inscricao.getAtividade().getTitulo() + "\" foi cancelada.");
    }
}
