# Examen - Conteneur d'agents (Design Patterns et POA)

Application console qui gère un conteneur d'agents. Chaque agent possède un nom et une liste de
transactions, s'abonne aux autres agents et traite les notifications reçues selon une stratégie
remplaçable à l'exécution. Les préoccupations techniques (journalisation, cache, sécurité) sont
tissées par des aspects.

## 1. Diagramme de classes simplifié

```mermaid
classDiagram
    class Transaction {
        -String id
        -Date date
        -double montant
        -TransactionType type
        +builder() Builder
        +copy() Transaction
        +toBuilder() Builder
    }
    class Builder {
        +id(String) Builder
        +date(Date) Builder
        +montant(double) Builder
        +type(TransactionType) Builder
        +build() Transaction
    }
    class AgentService {
        <<interface>>
        +addTransaction(Transaction)
        +subscribeTo(AgentService)
        +setStrategy(NotificationStrategy)
        +display()
        +getBiggestTransaction() Transaction
        +duplicate(String) Agent
    }
    class Agent {
        -String name
        -List~Transaction~ transactions
        -List~AgentObserver~ observers
        -NotificationStrategy strategy
    }
    class AgentObserver {
        <<interface>>
        +update(AgentEvent)
    }
    class AgentObservable {
        <<interface>>
        +addObserver(AgentObserver)
        +removeObserver(AgentObserver)
    }
    class AgentEvent {
        -String agentName
        -Transaction transaction
    }
    class NotificationStrategy {
        <<interface>>
        +handle(String, AgentEvent)
        +describe() String
    }
    class DefaultStrategy
    class ScoringStrategy {
        -double solde
    }
    class HistoryStrategy {
        -List~Transaction~ history
    }
    class ContainerService {
        <<interface>>
        +addAgent(String) AgentService
        +duplicateAgent(String, String) AgentService
        +removeAgent(String)
        +findAgent(String) AgentService
        +plug(HDMI)
        +displayState()
    }
    class AgentContainer {
        -static ContainerService instance
        -Map~String, AgentService~ agents
        -List~HDMI~ displays
        +getInstance() ContainerService
    }
    class HDMI {
        <<interface>>
        +view(byte[])
    }
    class VGA {
        <<interface>>
        +print(String)
    }
    class ConsoleScreen
    class VgaProjector
    class VgaToHdmiAdapter

    Transaction *-- Builder
    Transaction --> TransactionType
    AgentService --|> AgentObserver
    AgentService --|> AgentObservable
    Agent ..|> AgentService
    Agent --> NotificationStrategy
    Agent "1" o-- "*" Transaction
    Agent --> AgentEvent
    AgentEvent --> Transaction
    DefaultStrategy ..|> NotificationStrategy
    ScoringStrategy ..|> NotificationStrategy
    HistoryStrategy ..|> NotificationStrategy
    AgentContainer ..|> ContainerService
    AgentContainer "1" o-- "*" AgentService
    AgentContainer --> HDMI
    ConsoleScreen ..|> HDMI
    VgaProjector ..|> VGA
    VgaToHdmiAdapter ..|> HDMI
    VgaToHdmiAdapter --> VGA
```

## 2. Patterns utilisés

| Pattern | Où | Pourquoi |
| --- | --- | --- |
| Builder | `Transaction.Builder` | la transaction a quatre champs et des règles de validation ; le constructeur privé interdit un objet incomplet |
| Prototype | `Transaction.copy()`, `Agent.duplicate()` | dupliquer une transaction ou archiver un agent sans reconstruire les données une à une |
| Singleton | `AgentContainer.getInstance()` | le conteneur existe en une seule instance dans l'application |
| Observer | `AgentObservable`, `AgentObserver`, `AgentEvent` | un agent notifie les agents abonnés à chaque nouvelle transaction |
| Strategy | `NotificationStrategy` et ses implémentations | le traitement d'une notification change à l'exécution, et de nouvelles stratégies s'ajoutent sans modifier l'agent |
| Adapter | `VgaToHdmiAdapter` | brancher un afficheur VGA sur un conteneur qui ne connaît que l'interface standard HDMI |
| Proxy | `AspectWeaver` | les aspects techniques sont appliqués par un proxy construit autour de l'objet métier |

Patterns supplémentaires proposés (question 5) :

- **Proxy** : déjà utilisé pour le tissage des aspects, il isole le code métier du code technique.
- **Factory Method** : une fabrique de stratégies permettrait de choisir `ScoringStrategy` ou
  `HistoryStrategy` à partir d'un simple libellé de configuration.
- **Composite** : utile si l'application doit un jour gérer des conteneurs de conteneurs
  (agences, puis groupes d'agences) avec les mêmes opérations.
- **State** : le cycle de vie d'un agent (actif, suspendu, archivé) se prêterait à un état explicite
  plutôt qu'à des drapeaux booléens.

## 3. Aspects techniques

| Annotation | Aspect | Effet |
| --- | --- | --- |
| `@Log` | `LoggingAspect` | journalise le début, la fin et la durée en millisecondes de la méthode |
| `@Cachable` | `CachingAspect` | mémorise le résultat ; posée sur `getBiggestTransaction()`, l'entrée est invalidée dès qu'une transaction est ajoutée à l'agent |
| `@SecuredBy(roles = {...})` | `SecurityAspect` | vérifie qu'un utilisateur est connecté et possède l'un des rôles attendus |

Les utilisateurs de démonstration sont déclarés dans `SecurityContext` : `root/1234` (ADMIN, TRADER),
`alice/alice` (TRADER) et `guest/guest` (aucun rôle).

Les agents sont créés à l'exécution par le conteneur : les aspects ne peuvent donc pas être déclarés
dans un contexte Spring statique. `AspectWeaver` construit le proxy à la demande avec
`AspectJProxyFactory`, ce qui donne le même résultat pour un objet créé dynamiquement. Comme avec
Spring AOP, un appel interne d'une méthode de l'objet vers une autre méthode du même objet ne
traverse pas le proxy et n'est donc pas intercepté.

## 4. Organisation

```
src/main/java/ma/glsid/designpatterns/exam
├── model        Transaction, TransactionType (Builder + Prototype)
├── observer     AgentEvent, AgentObserver, AgentObservable
├── strategy     NotificationStrategy, Default, Scoring, History
├── agent        AgentService, Agent
├── container    ContainerService, AgentContainer (Singleton)
├── display      HDMI, ConsoleScreen, VGA, VgaProjector, VgaToHdmiAdapter
├── aop          Log, Cachable, SecuredBy, aspects et AspectWeaver
├── security     SecurityContext
└── demo         TransactionDemo, AgentDemo, ContainerDemo
```

## 5. Compilation et exécution

Prérequis : JDK 8 ou plus récent et Maven 3.9.

```powershell
mvn clean package
mvn exec:java "-Dexec.mainClass=ma.glsid.designpatterns.exam.Application"
```

Chaque démonstration possède aussi son propre `main` :

```powershell
mvn exec:java "-Dexec.mainClass=ma.glsid.designpatterns.exam.demo.TransactionDemo"
mvn exec:java "-Dexec.mainClass=ma.glsid.designpatterns.exam.demo.AgentDemo"
mvn exec:java "-Dexec.mainClass=ma.glsid.designpatterns.exam.demo.ContainerDemo"
```
