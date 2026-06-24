package jinmen.engine;

import jinmen.model.Player;
import jinmen.model.Role;
import jinmen.model.Team;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

public class PlayerRoster {

    private final List<Player> players = new ArrayList<>();
    private final Random rng = new Random();

    public PlayerRoster() {
        buildDefaultRoster();
    }

    private void buildDefaultRoster() {
        players.clear();
        List<Role> roles = new ArrayList<>();
        for (int i = 0; i < Role.SOLDIER.getDefaultCount(); i++) roles.add(Role.SOLDIER);
        roles.add(Role.INTELLIGENCE);
        roles.add(Role.PATROL);
        roles.add(Role.ENGINEER);
        for (int i = 0; i < Role.INFILTRATOR.getDefaultCount(); i++) roles.add(Role.INFILTRATOR);
        roles.add(Role.RADIO);

        Collections.shuffle(roles, rng);

        for (int id = 1; id <= roles.size(); id++) {
            players.add(new Player(id, "玩家 " + id, roles.get(id - 1)));
        }
    }

    public void reset() { buildDefaultRoster(); }

    public Optional<Player> findById(int id) {
        return players.stream().filter(p -> p.getId() == id).findFirst();
    }

    public List<Player> getAll() {
        return Collections.unmodifiableList(players);
    }

    public List<Player> getAlive() {
        return players.stream().filter(Player::isAlive).collect(Collectors.toList());
    }

    public List<Player> getByTeam(Team team) {
        return players.stream()
                .filter(p -> p.getTeam() == team)
                .collect(Collectors.toList());
    }

    public List<Player> getAliveByTeam(Team team) {
        return players.stream()
                .filter(p -> p.getTeam() == team && p.isAlive())
                .collect(Collectors.toList());
    }

    public long countAlive(Team team) {
        return getAliveByTeam(team).size();
    }

    public boolean allCcpEliminated() {
        return countAlive(Team.CCP) == 0;
    }

    public void eliminate(int playerId) {
        findById(playerId).ifPresent(Player::eliminate);
    }

    public void revive(int playerId) {
        findById(playerId).ifPresent(Player::revive);
    }

    public void toggleSuspect(int playerId) {
        findById(playerId).ifPresent(Player::toggleSuspected);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Player p : players) {
            sb.append(p).append("\n");
        }
        return sb.toString();
    }
}
