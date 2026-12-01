package likelion.project.lionbank.transaction.repository;

import likelion.project.lionbank.transaction.entity.AccountTransaction;
//AccountTransaction: Repository가 관리할 Entity 클래스
import org.springframework.data.jpa.repository.JpaRepository;
//JpaRepository: Spring Data JPA가 제공하는 인터페이스, 기본적인 DB 저장·조회·수정·삭제 기능을 제공

public interface AccountTransactionRepository extends JpaRepository<AccountTransaction, Long>{
    //Long: Entity의 기본키인 id의 자료형.
}
