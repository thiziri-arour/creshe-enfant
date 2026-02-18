// package com.demo.springJwt.repository;

// import org.springframework.data.jpa.repository.JpaRepository;
// import org.springframework.data.jpa.repository.Query;
// import org.springframework.stereotype.Repository;

// import com.demo.springJwt.model.Token;

// import java.util.List;
// import java.util.Optional;

//  @Repository
// public interface TokenRepository extends JpaRepository<Token, Long> {


//     @Query("""
// select t from Token t inner join UserApp u on t.user.id = u.id
// where t.user.id = :userId and t.loggedOut = false
// """)
//     List<Token> findAllTokensByUser(Long long1);

//     Optional<Token> findByToken(String token);
// }
package com.demo.springJwt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.demo.springJwt.model.Token;

import java.util.List;
import java.util.Optional;

@Repository
public interface TokenRepository extends JpaRepository<Token, Long> {

    @Query("""
select t from Token t inner join UserApp u on t.user.id = u.id
where t.user.id = :userId and t.loggedOut = false
""")
    List<Token> findAllTokensByUser(@Param("userId") Long userId);

    Optional<Token> findByToken(String token);
}
