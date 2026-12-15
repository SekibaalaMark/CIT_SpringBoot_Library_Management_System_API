package cit.backen.library.management.system.api.response;


import lombok.*;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> implements Serializable {
    String status;
    String message;
    T data;
}
