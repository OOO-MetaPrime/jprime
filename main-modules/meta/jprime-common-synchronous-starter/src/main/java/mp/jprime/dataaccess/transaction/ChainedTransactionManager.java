package mp.jprime.dataaccess.transaction;

import jakarta.annotation.Nullable;
import mp.jprime.dataaccess.transaction.events.JPTransactionEvent;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.TransactionStatus;

import java.util.Collection;

/**
 * Логика распределенных транзакций
 */
public interface ChainedTransactionManager extends PlatformTransactionManager {
  /**
   * Добавление событие после коммита
   *
   * @param event Событие
   */
  void addCommitEvent(JPTransactionEvent event);

  /**
   * Добавление действие после коммита
   *
   * @param runnable Действие
   */
  void addCommitEvent(Runnable runnable);

  /*
   * При открытии транзакции сразу резервируются соединения во всех зарегистрированных хранилищах
   * @see org.springframework.transaction.PlatformTransactionManager#getTransaction(org.springframework.transaction.TransactionDefinition)
   */
  TransactionStatus getTransactionStatus() throws TransactionException;

  /*
   * При открытии транзакции сразу резервируются соединения в указанных хранилищах
   * @see org.springframework.transaction.PlatformTransactionManager#getTransaction(org.springframework.transaction.TransactionDefinition)
   * @param dbCodes Коды хранилищ для распределенной транзакции
   */
  TransactionStatus getTransactionStatus(String... dbCodes) throws TransactionException;

  /*
   * При открытии транзакции сразу резервируются соединения в указанных хранилищах
   * @see org.springframework.transaction.PlatformTransactionManager#getTransaction(org.springframework.transaction.TransactionDefinition)
   * @param dbCodes Коды хранилищ для распределенной транзакции
   */
  TransactionStatus getTransactionStatus(Collection<String> dbCodes) throws TransactionException;

  /*
   * При открытии транзакции сразу резервируются соединения во всех зарегистрированных хранилищах
   * @see org.springframework.transaction.PlatformTransactionManager#getTransaction(org.springframework.transaction.TransactionDefinition)
   */
  @Override
  TransactionStatus getTransaction(@Nullable TransactionDefinition definition) throws TransactionException;

  /*
   * При открытии транзакции сразу резервируются соединения в указанных хранилищах (или всех, если dbCodes = null)
   * @see org.springframework.transaction.PlatformTransactionManager#getTransaction(org.springframework.transaction.TransactionDefinition)
   * @param dbCodes Коды хранилищ для распределенной транзакции
   */
  TransactionStatus getTransaction(@Nullable TransactionDefinition definition, String... dbCodes) throws TransactionException;

  /*
   * При открытии транзакции сразу резервируются соединения в указанных хранилищах (или всех, если dbCodes = null)
   * @see org.springframework.transaction.PlatformTransactionManager#getTransaction(org.springframework.transaction.TransactionDefinition)
   * @param dbCodes Коды хранилищ для распределенной транзакции
   */
  TransactionStatus getTransaction(@Nullable TransactionDefinition definition, Collection<String> dbCodes) throws TransactionException;
}