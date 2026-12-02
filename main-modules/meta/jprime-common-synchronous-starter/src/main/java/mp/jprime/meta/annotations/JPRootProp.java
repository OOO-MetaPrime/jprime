package mp.jprime.meta.annotations;

/**
 * Аннотация для свойств объекта
 */
public @interface JPRootProp {
  /**
   * Код свойства
   *
   * @return Код
   */
  String prop();

  /**
   * Код атрибута
   *
   * @return Код
   */
  String attr();
}
