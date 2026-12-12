package org.example.cratoflowbackend.config;

import org.example.cratoflowbackend.dto.request.VendorRequest;
import org.example.cratoflowbackend.entity.Vendor;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.modelmapper.ModelMapper;

@Configuration
public class VedorConfig {

    @Bean
    public ModelMapper modelMapper() {

        ModelMapper modelMapper = new ModelMapper();

        modelMapper.getConfiguration()
                .setMatchingStrategy(MatchingStrategies.STRICT);

        modelMapper.typeMap(VendorRequest.class, Vendor.class)
                .addMappings(mapper -> {

                    mapper.skip(Vendor::setId);

                    mapper.skip(Vendor::setUpdatedInfo);

                });

        return modelMapper;


    }
}
