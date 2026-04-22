package com.rytways.specifications;

import org.springframework.data.jpa.domain.Specification;
import com.rytways.model.ManageBankAccountsEntity;

public class BankAccountSpec {

    public static Specification<ManageBankAccountsEntity> bankNameLike(String bankName) {
        return (root, query, builder) ->
                (bankName == null || bankName.trim().isEmpty())
                        ? builder.conjunction()
                        : builder.like(builder.lower(root.get("bankName")),
                        "%" + bankName.toLowerCase() + "%");
    }

    public static Specification<ManageBankAccountsEntity> accountNoLike(String accountNo) {
        return (root, query, builder) ->
                (accountNo == null || accountNo.trim().isEmpty())
                        ? builder.conjunction()
                        : builder.like(root.get("accountNo"), "%" + accountNo + "%");
    }

   

}
