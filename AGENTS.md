# Scoop Android

## 레이어와 모듈

아래 경로의 `xxx` 자리에 기능 이름을 넣는다.

| 모듈 | 역할 |
| --- | --- |
| `:app` | 단일 `MainActivity`를 진입점으로 사용한다. `ScoopNavHost`가 Navigation 3 백 스택을 관리하고 피처 화면을 연결한다. |
| `:core:common` | Android에 의존하지 않는 MVI 상태 전이 계약인 `Reducer`를 제공한다. |
| `:core:ui` | 피처 ViewModel에서 사용하는 MVI `BaseViewModel`을 제공한다. |
| `:core:network` | 공용 OkHttp 클라이언트와 Retrofit 설정을 Hilt로 제공한다. |
| `:core:datastore` | 앱에서 공유하는 Preferences DataStore를 제공한다. |
| `:core:designsystem` | 디자인 시스템(컬러, 타이포그래피, 간격, 모양, 아이콘 토큰)을 제공한다. |
| `:core:resource` | 앱에 번들하는 아이콘, PNG, 스플래시 이미지를 관리한다. |
| `:feature:xxx:api` | 화면 진입에 필요한 목적지 키와 인자를 공개한다. |
| `:feature:xxx:impl` | 화면을 구현하고 앱 호스트가 호출할 화면 등록 함수를 제공한다. |
| `:feature:xxx:demo` | 피처 단독 실행이 필요할 때 추가하는 앱 모듈이다. 자체 런처와 앱 ID를 사용한다. |
| `:data:xxx` | 저장소 인터페이스와 구현체를 두고, 기능에 필요한 데이터를 조회·저장한다. 또한 외부 데이터 형식을 앱에서 사용할 모델로 변환한다. |
| `:domain:xxx` | 도메인 모델과 유스케이스를 둔다. 유스케이스는 데이터 레이어의 저장소를 사용한다. |
| `:baselineprofile` | 앱 시작 프로필을 생성하고 콜드 스타트를 측정한다. |
| `build-logic/` | Android 모듈과 Compose·Hilt·Coroutines에 적용할 공통 Gradle 플러그인을 관리한다. |

## 피처 작업

- 코드 의존 방향은 `:feature:xxx:impl → :domain:xxx → :data:xxx`이다. 저장소 계약과 구현은 데이터에 두고, 유스케이스는 도메인에서 생성자 주입한다. 원격 응답 DTO와 로컬 Entity는 해당 데이터소스의 실제 구현 모듈에 둔다.
- 목적지 키는 피처의 `:api`에 `@Serializable NavKey`로 선언한다. `:impl`은 화면 등록 함수를 제공하고, 피처 간 이동은 콜백으로 요청한다. 백 스택 변경은 앱 호스트가 담당한다. 데모는 같은 등록 함수를 사용하고 자체 진입 키로 시작한다.
- 피처 ViewModel은 `@HiltViewModel`과 `BaseViewModel`을 사용한다. 생성 시 진입 인자가 필요하면 `entry`에서 받은 키를 피처의 assisted factory에 전달한다. 본 앱과 데모 호스트는 ViewModel의 수명을 Navigation 3 엔트리에 맞춘다.
- 피처의 `contract` 패키지에 `UiState`, `Event`, `SideEffect`, `Reducer`를 둔다. Reducer는 현재 상태와 이벤트로 다음 상태와 효과만 계산한다. 유스케이스 호출은 ViewModel에서 수행하고 결과를 이벤트로 전달한다.
- Route는 `collectAsStateWithLifecycle()`로 상태를 구독하고, 같은 파일의 private 함수에서 단발성 효과를 수집한다. Screen은 상태와 필요한 콜백을 받는다.
- 시스템 바 인셋은 피처 화면에서 처리한다. 일반 화면은 `Scaffold`의 `innerPadding`을 본문에 한 번 적용하고, 전체 화면은 버튼 등 보호할 요소에만 여백을 적용한다.

## 공통 작업 규칙

- 새로 작성하거나 수정하는 Kotlin 호출은 언어가 허용하는 모든 인자에 이름을 명시한다. 후행 람다는 인자 이름을 생략할 수 있다.
- 새 모듈은 `settings.gradle.kts`에 등록하고, 라이브러리 버전은 `gradle/libs.versions.toml`에서 관리한다. Android 모듈은 `build-logic`의 기존 컨벤션 플러그인을 사용한다. minSdk 30과 앱 릴리스의 R8·리소스 축소는 공통 설정을 따른다.
- 공용 이미지 에셋은 `:core:resource`에서 먼저 찾는다. Android `res` 파일을 직접 생성하지 않는다. 필요한 에셋이 없으면 연결 위치의 `TODO(resource-owner)`에 필요한 리소스와 용도를 적는다.
- 기존 동작은 코드와 호출부에서 확인한다. 요청에서 확정할 수 없는 동작이나 공통 규격 변경이 필요한 경우 해당 변경 전에 확인한다.
