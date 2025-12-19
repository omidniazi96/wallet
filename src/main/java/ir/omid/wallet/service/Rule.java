package ir.omid.wallet.service;

@FunctionalInterface
public interface Rule<T> {
  void check(T t);

  default Rule<T> and(Rule<T> other) {
    return t -> { this.check(t); other.check(t); };
  }
}
