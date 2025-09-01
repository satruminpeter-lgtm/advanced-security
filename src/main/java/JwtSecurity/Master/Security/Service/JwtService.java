package JwtSecurity.Master.Security.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;


@Service
public class JwtService {
    private final SecretKey secretKey;


    public JwtService(@Value("${jwt.secret}")String secret) {
        byte[] decodedKey = Base64.getDecoder().decode(secret);
        this.secretKey = Keys.hmacShaKeyFor(decodedKey);
    }

//generate token
    public String generateToken(String username) {
        long expirationMillis = 1000 * 60 * 60; // 1 hour
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new java.util.Date(System.currentTimeMillis()))
                .setExpiration(new java.util.Date(System.currentTimeMillis() + expirationMillis))
                .signWith(secretKey) // sign with the generated secret key
                .compact();
    }

    //extract username
    public String extractUsername(String token){
        return getClaims(token).getSubject();
    }
    //validate Token
    public boolean isTokenValid(String token, UserDetails userDetails){
        final String username=extractUsername(token);
        return(username.equals(userDetails.getUsername())&&!isTokenExpired(token));
    }
    //check token expireddate
    public boolean isTokenExpired(String token){
        return  getClaims(token).getExpiration().before(new java.util.Date());
    }

    private Claims getClaims(String token){
        return Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
