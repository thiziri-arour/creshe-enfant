package com.demo.springJwt.repository;


import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;


import com.demo.springJwt.model.Preins;


@Repository
public interface PreinsRepository extends JpaRepository<Preins , Long>{
    
   

}

    



