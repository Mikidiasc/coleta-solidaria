# Coleta Solidária — app Android (Compose + Firebase)

Implementação das telas do protótipo navegável do Figma.

## O que funciona com o Firebase

| Área | Funcionalidade |
|---|---|
| Acesso | Login com **Tipo de usuário** (Morador/Catador), cadastro de morador e de catador, "Esqueci minha senha", sessão mantida ao reabrir o app, botão de sair |
| Morador | Agendar coleta (endereço, data dd/mm, horário, materiais), listar suas coletas em tempo real, ver detalhe com linha do tempo, cancelar coleta **pendente** |
| Catador | Ver coletas pendentes, aceitar coleta, ver "Minhas coletas" (aceitas, agrupadas por data), registrar conclusão com peso por material, histórico com totais |
| Calculado das coletas | Pontos do morador (+50 por coleta concluída), nível, kg reciclados, CO₂ evitado (estimativa: 1,5 kg de CO₂ por kg) e **ranking geral** (só moradores que já agendaram alguma coleta) |

Fora do escopo:
- **Aprender**: tela em branco (`ui/screens/resident/learn/ResidentLearnScreen.kt`), a cargo de outra pessoa da equipe.
- **Cooperativas e pontos de coleta**: não implementado.

## Configuração no console do Firebase

1. **Authentication → Método de login → E-mail/senha**: ativar.
2. **Realtime Database → Regras**: colar o conteúdo de `database.rules.json` (na raiz do projeto) e publicar.
   As regras garantem que:
   - cada usuário só lê e escreve o próprio perfil;
   - só moradores criam coletas e só o dono cancela uma coleta pendente;
   - só catadores aceitam coletas pendentes, e só quem aceitou registra a conclusão.
   Elas também criam os índices (`.indexOn`) usados nas consultas.

## Estrutura dos dados

```
users/{uid}        nome, e-mail, type (RESIDENT | COLLECTOR), endereço/bairro (morador),
                   cooperativa (opcional)/região/materiais (catador)
pickups/{id}       residentId, residentName, address, neighborhood, complement,
                   date (yyyy-MM-dd), timeSlot, materials[],
                   status (PENDING | ACCEPTED | COMPLETED | CANCELLED),
                   collectorId, collectorName, createdAt, acceptedAt, completedAt,
                   cancelledAt, weightsKg{material: kg}
```

Aceitar, cancelar e concluir usam **transações** do Realtime Database. Assim, dois catadores
não aceitam a mesma coleta, e o morador não cancela uma coleta que acabou de ser aceita.

## Organização do código

```
data/       DTOs, repositórios Firebase (Auth e coletas), helpers
domain/     modelos (UserProfile, Pickup, MaterialType, TimeSlot, PickupStatus...) e interfaces
ui/
  components/   top bar, cards, chips de status, campo de texto, botões
  navigation/   rotas, NavHost e barras inferiores (morador e catador)
  screens/
    welcome, login, signup
    resident/   home, schedule, pickups, detail, impact, learn
    collector/  available, detail, pickups, history
  theme/        cores do protótipo (verde), tema claro/escuro
util/       datas em pt-BR, números, validação, máscara dd/mm
```

O código antigo do template de finanças (transações, saldo, relatórios) foi removido.
