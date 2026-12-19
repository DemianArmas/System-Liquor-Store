package ec.edu.espe.systemliquorstore.model;

public record UserAccount(String username, Role role, boolean active, Credentials credentials) {
    public record Credentials(String algorithm, String salt, String hash, int iterations) {
        @Override
        public String toString() {
            return "[protected]";
        }
    }
}
