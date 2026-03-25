public class JwtTest {

    public static void main(String[] args) {

        String token = JwtUtil.generateToken("test@gmail.com", "admin");
        System.out.println("Generated Token:");
        System.out.println(token);

        System.out.println("\nValidating Token...");

        System.out.println(
                JwtUtil.validateToken(token).get("role")
        );
    }
}