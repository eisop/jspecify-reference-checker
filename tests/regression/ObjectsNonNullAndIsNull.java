// Copyright 2026 The JSpecify Authors
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//      http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

// `Objects.nonNull(x)` refines `x` like `x != null`, and `Objects.isNull(x)` like `x == null`.

import java.util.Objects;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
abstract class ObjectsNonNullAndIsNull {
  @Nullable Object field;

  abstract @Nullable Object method();

  void nonNull(@Nullable Object o) {
    if (Objects.nonNull(o)) {
      o.toString();
    } else {
      // :: error: dereference
      o.toString();
    }
  }

  void isNull(@Nullable Object o) {
    if (Objects.isNull(o)) {
      // :: error: dereference
      o.toString();
    } else {
      o.toString();
    }
  }

  void notNonNull(@Nullable Object o) {
    if (!Objects.nonNull(o)) {
      // :: error: dereference
      o.toString();
      return;
    }
    o.toString();
  }

  void notIsNull(@Nullable Object o) {
    if (!Objects.isNull(o)) {
      o.toString();
      return;
    }
    // :: error: dereference
    o.toString();
  }

  void conjunction(@Nullable Object o, @Nullable Object p) {
    if (Objects.nonNull(o) && !Objects.isNull(p)) {
      o.toString();
      p.toString();
    }
  }

  void fieldArgument() {
    if (Objects.nonNull(field)) {
      field.toString();
    }
    if (!Objects.isNull(this.field)) {
      this.field.toString();
    }
  }

  void methodCallArgument() {
    if (Objects.nonNull(method())) {
      method().toString();
    }
    if (!Objects.isNull(method())) {
      method().toString();
    }
  }

  void reassigned(@Nullable Object o, @Nullable Object p) {
    if (Objects.nonNull(o)) {
      o = p;
      // :: error: dereference
      o.toString();
    }
  }

  void fieldReassigned(@Nullable Object p) {
    if (!Objects.isNull(field)) {
      field = p;
      // :: error: dereference
      field.toString();
    }
  }

  // As for `o == null`, the branch in which a non-null variable is null reports a dereference.
  void nonNullDeclared(Object o) {
    if (Objects.isNull(o)) {
      // :: error: dereference
      o.toString();
    }
    if (!Objects.nonNull(o)) {
      // :: error: dereference
      o.toString();
    }
  }

  // Not java.util.Objects.
  static class OtherObjects {
    static boolean nonNull(@Nullable Object o) {
      return true;
    }
  }

  void otherNonNull(@Nullable Object o) {
    if (OtherObjects.nonNull(o)) {
      // :: error: dereference
      o.toString();
    }
  }
}
