package com.fitness.gateway;

import com.fitness.gateway.user.ResisterRequest;
import com.fitness.gateway.user.UserService;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
@Slf4j
@RequiredArgsConstructor
public class KeyClockUserSyncFilter implements WebFilter {

 private final UserService userService;
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String token=exchange.getRequest().getHeaders().getFirst("Authorization");
        ResisterRequest resisterRequest=getUserDetails(token);
        String userId=exchange.getRequest().getHeaders().getFirst("X-User-ID");
       if(userId==null){
           userId=resisterRequest.getKeyClockId();
       }
       if(userId !=null && token !=null){
           String finalUserId = userId;
           return userService.vlaidateUser(userId)
                   .flatMap(exist ->{
                       if (!exist){
                          if(resisterRequest != null){
                              return userService.resisterUser(resisterRequest)
                                      .then(Mono.empty());
                          }else {
                              return Mono.empty();
                          }
                       }else {
                           log.info("User Already Exist , Skipping sync.");
                           return Mono.empty();
                       }

                   })
                   .then(Mono.defer(()->{
                       ServerHttpRequest mutatedRequest=exchange.getRequest().mutate()
                               .header("X-User-ID", finalUserId)
                               .build();

                       return chain.filter(exchange.mutate().request(mutatedRequest).build());
                   }));
       }
        return chain.filter(exchange);
    }

    private ResisterRequest getUserDetails(String token) {
        try {
            String tokenWithoutBearer =token.replace("Bearer","").trim();
            SignedJWT signedJWT=SignedJWT.parse(tokenWithoutBearer);
            JWTClaimsSet claims=signedJWT.getJWTClaimsSet();

            ResisterRequest request=new ResisterRequest();
            request.setEmail(claims.getStringClaim("email"));
            request.setKeyClockId(claims.getStringClaim("sub"));
            request.setFirstname(claims.getStringClaim("given_name"));
            request.setLastname(claims.getStringClaim("family_name"));
            request.setPassword("dummy@123123");

            return request;

        } catch (Exception e) {
           e.printStackTrace();
           return null;

        }
    }
}
