package com.security.spring_security.service;

import com.security.spring_security.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {

    private String secretKey = null;

    public String generateToken(User user) {
        Map<String, Object> claims = new HashMap<>();
       return Jwts.builder()
                .claims(claims)
                .subject(user.getUserName())
                .issuer("DCB")
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(generateKey())
                .compact();
    }

    private SecretKey generateKey(){
        byte[] decode = Decoders.BASE64.decode(getSecretKey()); //decode the below base 64 key
        return Keys.hmacShaKeyFor(decode); //using hmacShaKey again encode the key
    }

    public String getSecretKey(){
        return secretKey = "31fe15d23a1ab6b9674aa973340cb88c49324c3b31ecb91eb43ee0a916bf9e73";
    }

    public String extractUserName(String token) {
        return extractClaims(token, Claims::getSubject); // pass token and getSubject method/function from Claims interface
    }

    private <T> T extractClaims(String token, Function<Claims,T> claimResolver) {
        Claims claims = extractClaimsFromToken(token);
        return claimResolver.apply(claims); //this will apply get subject function from Claims
    }

    private Claims extractClaimsFromToken(String token) {
       return Jwts.parser().verifyWith(generateKey()) //verify your token with secret key
                .build()
                .parseSignedClaims(token) // add token here to parse it
                .getPayload(); //get the data
    }

    public boolean isTokenValid(String token, UserDetails userDetails) { //get username from token and get username from userDetails, now check if both matches or not
        final String userName = extractUserName(token);
        return (userName.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    private boolean isTokenExpired(String token) {
          //check if expiration date is before current date
        return extractClaims(token,Claims::getExpiration).before(new Date());
    }
}
