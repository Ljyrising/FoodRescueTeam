#ifndef KONAN_LIBKN_H
#define KONAN_LIBKN_H
#ifdef __cplusplus
extern "C" {
#endif
#ifdef __cplusplus
typedef bool            libkn_KBoolean;
#else
typedef _Bool           libkn_KBoolean;
#endif
typedef unsigned short     libkn_KChar;
typedef signed char        libkn_KByte;
typedef short              libkn_KShort;
typedef int                libkn_KInt;
typedef long long          libkn_KLong;
typedef unsigned char      libkn_KUByte;
typedef unsigned short     libkn_KUShort;
typedef unsigned int       libkn_KUInt;
typedef unsigned long long libkn_KULong;
typedef float              libkn_KFloat;
typedef double             libkn_KDouble;
typedef float __attribute__ ((__vector_size__ (16))) libkn_KVector128;
typedef void*              libkn_KNativePtr;
struct libkn_KType;
typedef struct libkn_KType libkn_KType;

typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_kotlin_Byte;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_kotlin_Short;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_kotlin_Int;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_kotlin_Long;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_kotlin_Float;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_kotlin_Double;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_kotlin_Char;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_kotlin_Boolean;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_kotlin_Unit;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_kotlin_UByte;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_kotlin_UShort;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_kotlin_UInt;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_kotlin_ULong;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_kotlin_Array;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_JsonValue_Obj;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_JsonValue;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_kotlin_collections_Map;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_kotlin_Any;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_JsonValue_Arr;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_kotlin_collections_List;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_JsonValue_Str;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_JsonValue_Num;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_JsonValue_Bool;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_JsonValue_Null;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_JsonParseException;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_Json;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_local_StorageKeys;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_local_SnapshotDecodeResult;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_local_SnapshotDecodeResult_Success;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_local_SnapshotDecodeResult_Failure;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_local_SnapshotCodec;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_local_RecipeCacheCodec;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_RecipeCache;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_local_TranslationCacheCodec;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper_Parsed;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper_Parsed_Success;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper_Parsed_Failure;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_remote_ProductDto;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_remote_ProductParseResult;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_remote_ProductParseResult_Found;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_remote_ProductParseResult_NotFound;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_remote_ProductParseResult_Malformed;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_remote_OpenFoodFactsMapper;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_remote_TheMealDbMapper;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_kotlin_collections_Set;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_OpResult;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_OpResult_Success;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_OpResult_Failure;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_CoreLoadResult;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_CoreLoadResult_Ready;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_CoreLoadResult_RecoverableError;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_CoreRepository;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_platform_LocalStore;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_platform_DateProvider;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_platform_IdGenerator;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_ProductMemory;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_ProductLookupResult;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_ProductLookupResult_Success;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_ProductLookupResult_NotFound;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_ProductLookupResult_NetworkError;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_ProductRepository;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_platform_HttpEngine;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_ProductSuggestion;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcomeStatus;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcomeStatus_SUCCESS;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcomeStatus_PARTIAL_SUCCESS;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcomeStatus_OFFLINE_CACHE;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcomeStatus_FAILED;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcome;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_DetailOutcome;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_DetailOutcome_Success;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_DetailOutcome_Failure;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_RecipeRepository;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_RecipeRepository_Companion;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_SettingsRepository;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_TranslationRepository;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_TranslationOutcome;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_TranslationOutcome_Success;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_RecipeTranslation;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_TranslationOutcome_Failure;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_data_repository_TranslationRepository_Companion;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_StorageLocation;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_StorageLocation_REFRIGERATED;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_StorageLocation_FROZEN;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_StorageLocation_ROOM_TEMP;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_FoodStatus;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_FoodStatus_IN_STOCK;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_FoodStatus_RESCUED;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_FoodStatus_DISCARDED;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_FoodSource;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_FoodSource_MANUAL;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_FoodSource_BARCODE;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_RecordAction;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_RecordAction_RESCUED;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_RecordAction_DISCARDED;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_FoodItem;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_RescueRecord;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_RecipeSummary;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_RecipeIngredient;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_UserSettings;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_UserSettings_Companion;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_QueryStatus;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_QueryStatus_WAITING;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_QueryStatus_LOADING;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_QueryStatus_SUCCESS;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_QueryStatus_FAILED;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot_Companion;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_rules_CivilDate;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_rules_DateMath;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_rules_DateLabels;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_rules_DemoData;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_kotlin_Function0;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryGroup;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryGroup_EXPIRED;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryGroup_TODAY;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryGroup_WITHIN_3_DAYS;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryGroup_WITHIN_WEEK;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryGroup_SAFE;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_rules_RescueCandidate;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryRules;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_rules_IngredientMapping;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_rules_IngredientCatalog;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_rules_CategoryClassifier;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_rules_FetchedMeal;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_rules_RecipeRanking;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_rules_RecipeSteps;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_rules_DailyRescueCount;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_rules_MonthlyStats;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_rules_StatsSummary;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_rules_StatsRules;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_kotlin_Function1;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_rules_LocalDayParts;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_domain_rules_Validation;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_platform_PlatformDependencies;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_platform_HttpResult;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_kotlin_ByteArray;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_platform_StorageException;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_platform_NetworkException;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_kotlin_Throwable;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_platform_BaseDateProvider;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_AppStore;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_kotlinx_coroutines_flow_StateFlow;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_util_ImageLoader;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_kotlinx_coroutines_flow_SharedFlow;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_BottomTab;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_EditorInputMode;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_CoreUiState;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_CoreUiState_Loading;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_CoreUiState_Ready;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_CoreUiState_RecoverableError;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_BottomTab_FRIDGE;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_BottomTab_RESCUE;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_BottomTab_STATS;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_SubRoute;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_SubRoute_FoodEditor;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_SubRoute_RecipeDetailRoute;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_SubRoute_Settings;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_FoodConfirmAction;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_FoodConfirmAction_Eat;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_FoodConfirmAction_Discard;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_FoodCardModel;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_FridgeGroupModel;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_FridgeUiState;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_EditorMode;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_EditorMode_ADD;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_EditorMode_EDIT;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_EditorInputMode_MANUAL;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_EditorInputMode_BARCODE;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_EditorField;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_EditorField_NAME;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_EditorField_QUANTITY;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_EditorField_EXPIRY;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_EditorField_BARCODE;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_EditorField_SHELF_LIFE;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_Idle;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_Loading;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_Success;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_NotFound;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_Failed;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_EditorUiState;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_RescueCandidateModel;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_PlanStatus;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_PlanStatus_IDLE;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_PlanStatus_LOADING;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_PlanStatus_SUCCESS;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_PlanStatus_PARTIAL_SUCCESS;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_PlanStatus_OFFLINE_CACHE;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_PlanStatus_FAILED;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_RescueUiState;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_ConsumableFood;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_DetailUiState;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_DailyBarModel;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_HistoryRecordModel;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_StatsUiState;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_SettingsConfirm;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_SettingsConfirm_ClearCache;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_SettingsConfirm_RestoreDemo;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_presentation_SettingsUiState;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_kotlin_Pair;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_ui_theme_AppPalette;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_util_Formatters;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_util_Base64;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_util_ImageLoader_Companion;
typedef struct {
  libkn_KNativePtr pinned;
} libkn_kref_com_example_foodrescueteam_util_UrlEncode;

extern void* MainArkUIViewController(void* env);
extern libkn_KInt androidx_compose_ui_arkui_ArkUIViewController_getRendererTypeId();
extern void InitJsRenderNodeContext(void* env, void* nodeConstructor, void* statusModifyConstructor, libkn_KDouble ratio, libkn_KBoolean fixed);
extern void androidx_compose_ui_arkui_ArkUIViewController_aboutToAppear(void* controllerRef);
extern void androidx_compose_ui_arkui_ArkUIViewController_aboutToDisappear(void* controllerRef);
extern libkn_KLong androidx_compose_ui_arkui_ArkUIViewController_acquireLifecycleLimit(void* controllerRef, libkn_KInt maxStateOrdinal);
extern void androidx_compose_ui_arkui_ArkUIViewController_cancelSyncRefresh(void* controllerRef, libkn_KInt refreshId);
extern libkn_KBoolean androidx_compose_ui_arkui_ArkUIViewController_dispatchComposeKeyEvent(void* controllerRef, libkn_KLong keyCode, libkn_KInt nativeAction, libkn_KLong modifierKeyStates);
extern libkn_KBoolean androidx_compose_ui_arkui_ArkUIViewController_dispatchComposeMouseEvent(void* controllerRef, void* nativeMouseEvent);
extern libkn_KBoolean androidx_compose_ui_arkui_ArkUIViewController_dispatchComposePinchEvent(void* controllerRef, void* nativePinchEvent);
extern void androidx_compose_ui_arkui_ArkUIViewController_dispatchHoverEvent(void* controllerRef);
extern void androidx_compose_ui_arkui_ArkUIViewController_dispatchMouseEvent(void* controllerRef);
extern libkn_KBoolean androidx_compose_ui_arkui_ArkUIViewController_dispatchTouchEvent(void* controllerRef, void* nativeTouchEvent, libkn_KBoolean ignoreInteropView);
extern void AndroidxComposeUiArkuiArkUiViewControllerDraw(void* controllerRef, void* canvas);
extern libkn_KInt androidx_compose_ui_arkui_ArkUIViewController_findNodeIdAt(void* controllerRef, libkn_KFloat x, libkn_KFloat y);
extern const char* androidx_compose_ui_arkui_ArkUIViewController_getId(void* controllerRef);
extern void* AndroidxComposeUiArkuiArkUiViewControllerGetJsNode(void* controllerRef);
extern void* androidx_compose_ui_arkui_ArkUIViewController_getXComponentRender(void* controllerRef);
extern void androidx_compose_ui_arkui_ArkUIViewController_initFusionRendererNode(void* controllerRef, libkn_KBoolean enableCApi, void* rootContent, void* frameMgr);
extern void androidx_compose_ui_arkui_ArkUIViewController_initFusionRendererNodePreComposed(void* controllerRef, libkn_KBoolean enableCApi, void* rootContent, void* frameMgr, libkn_KBoolean isPreCompose);
extern void androidx_compose_ui_arkui_ArkUIViewController_keyboardWillHide(void* controllerRef);
extern void androidx_compose_ui_arkui_ArkUIViewController_keyboardWillShow(void* controllerRef, libkn_KFloat keyboardHeight);
extern libkn_KBoolean androidx_compose_ui_arkui_ArkUIViewController_onBackPress(void* controllerRef);
extern void androidx_compose_ui_arkui_ArkUIViewController_onConfigurationUpdate(void* controllerRef);
extern void androidx_compose_ui_arkui_ArkUIViewController_onFinalize(void* controllerRef);
extern void androidx_compose_ui_arkui_ArkUIViewController_onFocusEvent(void* controllerRef);
extern void androidx_compose_ui_arkui_ArkUIViewController_onFrame(void* controllerRef, libkn_KLong timestamp, libkn_KLong targetTimestamp);
extern void AndroidXComposeUIArkUIArkUIViewControllerOnIdle(void* controllerRef, libkn_KLong timeLeft);
extern void androidx_compose_ui_arkui_ArkUIViewController_onKeyEvent(void* controllerRef);
extern void androidx_compose_ui_arkui_ArkUIViewController_onPageHide(void* controllerRef);
extern void androidx_compose_ui_arkui_ArkUIViewController_onPageShow(void* controllerRef);
extern libkn_KInt androidx_compose_ui_arkui_ArkUIViewController_onSurfaceChanged(void* controllerRef, libkn_KInt width, libkn_KInt height);
extern void androidx_compose_ui_arkui_ArkUIViewController_onSurfaceCreated(void* controllerRef, void* xcomponentPtr, libkn_KInt width, libkn_KInt height);
extern void androidx_compose_ui_arkui_ArkUIViewController_onSurfaceDestroyed(void* controllerRef);
extern void androidx_compose_ui_arkui_ArkUIViewController_onSurfaceHide(void* controllerRef);
extern void androidx_compose_ui_arkui_ArkUIViewController_onSurfaceShow(void* controllerRef);
extern void androidx_compose_ui_arkui_ArkUIViewController_releaseLifecycleLimit(void* controllerRef, libkn_KLong token);
extern libkn_KInt androidx_compose_ui_arkui_ArkUIViewController_requestSyncRefresh(void* controllerRef);
extern const char* androidx_compose_ui_arkui_ArkUIViewController_sendMessage(void* controllerRef, const char* type, const char* message);
extern void androidx_compose_ui_arkui_ArkUIViewController_setContext(void* controllerRef, void* context);
extern void androidx_compose_ui_arkui_ArkUIViewController_setEnv(void* controllerRef, void* env);
extern void androidx_compose_ui_arkui_ArkUIViewController_setFusionRendererRootNode(void* controllerRef, void* rootFrameNode, void* uiContext);
extern void androidx_compose_ui_arkui_ArkUIViewController_setId(void* controllerRef, const char* id);
extern void androidx_compose_ui_arkui_ArkUIViewController_setLocaleAndStringProvider(void* controllerRef, void* provider);
extern void androidx_compose_ui_arkui_ArkUIViewController_setMessenger(void* controllerRef, void* messenger);
extern void androidx_compose_ui_arkui_ArkUIViewController_setRendererBackendId(void* controllerRef, libkn_KInt backendId);
extern void androidx_compose_ui_arkui_ArkUIViewController_setRootView(void* controllerRef, void* backRootView, void* foreRootView, void* touchableRootView);
extern void androidx_compose_ui_arkui_ArkUIViewController_setUIContext(void* controllerRef, void* uiContext);
extern void androidx_compose_ui_arkui_ArkUIViewController_setXComponentRender(void* controllerRef, void* render);
extern void androidx_compose_ui_platform_LowMemoryMonitor_notifyLowMemoryFromHost(libkn_KInt rawLevel);
extern libkn_KFloat androidx_compose_ui_arkui_ArkUIViewController_consumeOuterScroll(void* controllerRef, libkn_KFloat offsetVp, libkn_KInt sourceInt);
extern void androidx_compose_ui_arkui_ArkUIViewController_setNestedScrollInterop2(void* controllerRef, void* interop);
extern void androidx_compose_ui_arkui_ArkUIViewController_setParentScrollBridge(void* controllerRef, void* scroller);
extern void androidx_compose_ui_arkui_init(void* env, void* exports);

typedef struct {
  /* Service functions. */
  void (*DisposeStablePointer)(libkn_KNativePtr ptr);
  void (*DisposeString)(const char* string);
  libkn_KBoolean (*IsInstance)(libkn_KNativePtr ref, const libkn_KType* type);
  libkn_kref_kotlin_Byte (*createNullableByte)(libkn_KByte);
  libkn_KByte (*getNonNullValueOfByte)(libkn_kref_kotlin_Byte);
  libkn_kref_kotlin_Short (*createNullableShort)(libkn_KShort);
  libkn_KShort (*getNonNullValueOfShort)(libkn_kref_kotlin_Short);
  libkn_kref_kotlin_Int (*createNullableInt)(libkn_KInt);
  libkn_KInt (*getNonNullValueOfInt)(libkn_kref_kotlin_Int);
  libkn_kref_kotlin_Long (*createNullableLong)(libkn_KLong);
  libkn_KLong (*getNonNullValueOfLong)(libkn_kref_kotlin_Long);
  libkn_kref_kotlin_Float (*createNullableFloat)(libkn_KFloat);
  libkn_KFloat (*getNonNullValueOfFloat)(libkn_kref_kotlin_Float);
  libkn_kref_kotlin_Double (*createNullableDouble)(libkn_KDouble);
  libkn_KDouble (*getNonNullValueOfDouble)(libkn_kref_kotlin_Double);
  libkn_kref_kotlin_Char (*createNullableChar)(libkn_KChar);
  libkn_KChar (*getNonNullValueOfChar)(libkn_kref_kotlin_Char);
  libkn_kref_kotlin_Boolean (*createNullableBoolean)(libkn_KBoolean);
  libkn_KBoolean (*getNonNullValueOfBoolean)(libkn_kref_kotlin_Boolean);
  libkn_kref_kotlin_Unit (*createNullableUnit)(void);
  libkn_kref_kotlin_UByte (*createNullableUByte)(libkn_KUByte);
  libkn_KUByte (*getNonNullValueOfUByte)(libkn_kref_kotlin_UByte);
  libkn_kref_kotlin_UShort (*createNullableUShort)(libkn_KUShort);
  libkn_KUShort (*getNonNullValueOfUShort)(libkn_kref_kotlin_UShort);
  libkn_kref_kotlin_UInt (*createNullableUInt)(libkn_KUInt);
  libkn_KUInt (*getNonNullValueOfUInt)(libkn_kref_kotlin_UInt);
  libkn_kref_kotlin_ULong (*createNullableULong)(libkn_KULong);
  libkn_KULong (*getNonNullValueOfULong)(libkn_kref_kotlin_ULong);

  /* User functions. */
  struct {
    struct {
      struct {
        struct {
          struct {
            struct {
              struct {
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_data_JsonValue_Obj (*Obj)(libkn_kref_kotlin_collections_Map fields);
                  libkn_kref_kotlin_collections_Map (*get_fields)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Obj thiz);
                  libkn_kref_kotlin_collections_Map (*component1)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Obj thiz);
                  libkn_kref_com_example_foodrescueteam_data_JsonValue_Obj (*copy)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Obj thiz, libkn_kref_kotlin_collections_Map fields);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Obj thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Obj thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Obj thiz);
                } Obj;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_data_JsonValue_Arr (*Arr)(libkn_kref_kotlin_collections_List items);
                  libkn_kref_kotlin_collections_List (*get_items)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Arr thiz);
                  libkn_kref_kotlin_collections_List (*component1)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Arr thiz);
                  libkn_kref_com_example_foodrescueteam_data_JsonValue_Arr (*copy)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Arr thiz, libkn_kref_kotlin_collections_List items);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Arr thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Arr thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Arr thiz);
                } Arr;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_data_JsonValue_Str (*Str)(const char* value);
                  const char* (*get_value)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Str thiz);
                  const char* (*component1)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Str thiz);
                  libkn_kref_com_example_foodrescueteam_data_JsonValue_Str (*copy)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Str thiz, const char* value);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Str thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Str thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Str thiz);
                } Str;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_data_JsonValue_Num (*Num)(const char* raw);
                  const char* (*get_raw)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Num thiz);
                  libkn_kref_kotlin_Double (*asDoubleOrNull)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Num thiz);
                  libkn_kref_kotlin_Int (*asIntOrNull)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Num thiz);
                  libkn_kref_kotlin_Long (*asLongOrNull)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Num thiz);
                  const char* (*component1)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Num thiz);
                  libkn_kref_com_example_foodrescueteam_data_JsonValue_Num (*copy)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Num thiz, const char* raw);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Num thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Num thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Num thiz);
                } Num;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_data_JsonValue_Bool (*Bool)(libkn_KBoolean value);
                  libkn_KBoolean (*get_value)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Bool thiz);
                  libkn_KBoolean (*component1)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Bool thiz);
                  libkn_kref_com_example_foodrescueteam_data_JsonValue_Bool (*copy)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Bool thiz, libkn_KBoolean value);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Bool thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Bool thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Bool thiz);
                } Bool;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_data_JsonValue_Null (*_instance)();
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Null thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Null thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_data_JsonValue_Null thiz);
                } Null;
                libkn_KType* (*_type)(void);
              } JsonValue;
              struct {
                libkn_KType* (*_type)(void);
                libkn_kref_com_example_foodrescueteam_data_JsonParseException (*JsonParseException)(const char* message);
              } JsonParseException;
              struct {
                libkn_KType* (*_type)(void);
                libkn_kref_com_example_foodrescueteam_data_Json (*_instance)();
                libkn_kref_com_example_foodrescueteam_data_JsonValue (*parse)(libkn_kref_com_example_foodrescueteam_data_Json thiz, const char* text);
                libkn_kref_com_example_foodrescueteam_data_JsonValue (*parseOrNull)(libkn_kref_com_example_foodrescueteam_data_Json thiz, const char* text);
                const char* (*stringify)(libkn_kref_com_example_foodrescueteam_data_Json thiz, libkn_kref_com_example_foodrescueteam_data_JsonValue value);
              } Json;
              struct {
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_data_local_StorageKeys (*_instance)();
                  const char* (*get_RECIPE_CACHE)(libkn_kref_com_example_foodrescueteam_data_local_StorageKeys thiz);
                  const char* (*get_RECIPE_TRANSLATIONS)(libkn_kref_com_example_foodrescueteam_data_local_StorageKeys thiz);
                  const char* (*get_SNAPSHOT)(libkn_kref_com_example_foodrescueteam_data_local_StorageKeys thiz);
                } StorageKeys;
                struct {
                  struct {
                    libkn_KType* (*_type)(void);
                    libkn_kref_com_example_foodrescueteam_data_local_SnapshotDecodeResult_Success (*Success)(libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot snapshot);
                    libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot (*get_snapshot)(libkn_kref_com_example_foodrescueteam_data_local_SnapshotDecodeResult_Success thiz);
                    libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot (*component1)(libkn_kref_com_example_foodrescueteam_data_local_SnapshotDecodeResult_Success thiz);
                    libkn_kref_com_example_foodrescueteam_data_local_SnapshotDecodeResult_Success (*copy)(libkn_kref_com_example_foodrescueteam_data_local_SnapshotDecodeResult_Success thiz, libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot snapshot);
                    libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_data_local_SnapshotDecodeResult_Success thiz, libkn_kref_kotlin_Any other);
                    libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_data_local_SnapshotDecodeResult_Success thiz);
                    const char* (*toString)(libkn_kref_com_example_foodrescueteam_data_local_SnapshotDecodeResult_Success thiz);
                  } Success;
                  struct {
                    libkn_KType* (*_type)(void);
                    libkn_kref_com_example_foodrescueteam_data_local_SnapshotDecodeResult_Failure (*Failure)(const char* reason);
                    const char* (*get_reason)(libkn_kref_com_example_foodrescueteam_data_local_SnapshotDecodeResult_Failure thiz);
                    const char* (*component1)(libkn_kref_com_example_foodrescueteam_data_local_SnapshotDecodeResult_Failure thiz);
                    libkn_kref_com_example_foodrescueteam_data_local_SnapshotDecodeResult_Failure (*copy)(libkn_kref_com_example_foodrescueteam_data_local_SnapshotDecodeResult_Failure thiz, const char* reason);
                    libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_data_local_SnapshotDecodeResult_Failure thiz, libkn_kref_kotlin_Any other);
                    libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_data_local_SnapshotDecodeResult_Failure thiz);
                    const char* (*toString)(libkn_kref_com_example_foodrescueteam_data_local_SnapshotDecodeResult_Failure thiz);
                  } Failure;
                  libkn_KType* (*_type)(void);
                } SnapshotDecodeResult;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_data_local_SnapshotCodec (*_instance)();
                  libkn_kref_com_example_foodrescueteam_data_local_SnapshotDecodeResult (*decode)(libkn_kref_com_example_foodrescueteam_data_local_SnapshotCodec thiz, const char* text);
                  const char* (*encode)(libkn_kref_com_example_foodrescueteam_data_local_SnapshotCodec thiz, libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot snapshot);
                } SnapshotCodec;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_data_local_RecipeCacheCodec (*_instance)();
                  libkn_kref_com_example_foodrescueteam_domain_model_RecipeCache (*decode)(libkn_kref_com_example_foodrescueteam_data_local_RecipeCacheCodec thiz, const char* text);
                  const char* (*encode)(libkn_kref_com_example_foodrescueteam_data_local_RecipeCacheCodec thiz, libkn_kref_com_example_foodrescueteam_domain_model_RecipeCache cache);
                } RecipeCacheCodec;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_data_local_TranslationCacheCodec (*_instance)();
                  libkn_kref_kotlin_collections_Map (*decode)(libkn_kref_com_example_foodrescueteam_data_local_TranslationCacheCodec thiz, const char* text);
                  const char* (*encode)(libkn_kref_com_example_foodrescueteam_data_local_TranslationCacheCodec thiz, libkn_kref_kotlin_collections_Map items);
                } TranslationCacheCodec;
              } local;
              struct {
                struct {
                  struct {
                    struct {
                      libkn_KType* (*_type)(void);
                      libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper_Parsed_Success (*Success)(const char* text);
                      const char* (*get_text)(libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper_Parsed_Success thiz);
                      const char* (*component1)(libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper_Parsed_Success thiz);
                      libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper_Parsed_Success (*copy)(libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper_Parsed_Success thiz, const char* text);
                      libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper_Parsed_Success thiz, libkn_kref_kotlin_Any other);
                      libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper_Parsed_Success thiz);
                      const char* (*toString)(libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper_Parsed_Success thiz);
                    } Success;
                    struct {
                      libkn_KType* (*_type)(void);
                      libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper_Parsed_Failure (*Failure)(const char* message);
                      const char* (*get_message)(libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper_Parsed_Failure thiz);
                      const char* (*component1)(libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper_Parsed_Failure thiz);
                      libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper_Parsed_Failure (*copy)(libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper_Parsed_Failure thiz, const char* message);
                      libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper_Parsed_Failure thiz, libkn_kref_kotlin_Any other);
                      libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper_Parsed_Failure thiz);
                      const char* (*toString)(libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper_Parsed_Failure thiz);
                    } Failure;
                    libkn_KType* (*_type)(void);
                  } Parsed;
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper (*_instance)();
                  const char* (*get_BASE_URL)(libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper thiz);
                  const char* (*get_LANG_PAIR)(libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper thiz);
                  libkn_KInt (*get_MAX_QUERY_BYTES)(libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper thiz);
                  libkn_kref_kotlin_collections_List (*chunkText)(libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper thiz, const char* text, libkn_KInt maxBytes);
                  const char* (*decodeHtmlEntities)(libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper thiz, const char* text);
                  libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper_Parsed (*parseResponse)(libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper thiz, const char* body);
                  const char* (*translateUrl)(libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper thiz, const char* text);
                  libkn_KInt (*utf8Length)(libkn_kref_com_example_foodrescueteam_data_remote_MyMemoryMapper thiz, const char* text);
                } MyMemoryMapper;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_data_remote_ProductDto (*ProductDto)(const char* name, const char* brand, const char* specification, const char* category, const char* imageUrl);
                  const char* (*get_brand)(libkn_kref_com_example_foodrescueteam_data_remote_ProductDto thiz);
                  const char* (*get_category)(libkn_kref_com_example_foodrescueteam_data_remote_ProductDto thiz);
                  const char* (*get_imageUrl)(libkn_kref_com_example_foodrescueteam_data_remote_ProductDto thiz);
                  const char* (*get_name)(libkn_kref_com_example_foodrescueteam_data_remote_ProductDto thiz);
                  const char* (*get_specification)(libkn_kref_com_example_foodrescueteam_data_remote_ProductDto thiz);
                  const char* (*component1)(libkn_kref_com_example_foodrescueteam_data_remote_ProductDto thiz);
                  const char* (*component2)(libkn_kref_com_example_foodrescueteam_data_remote_ProductDto thiz);
                  const char* (*component3)(libkn_kref_com_example_foodrescueteam_data_remote_ProductDto thiz);
                  const char* (*component4)(libkn_kref_com_example_foodrescueteam_data_remote_ProductDto thiz);
                  const char* (*component5)(libkn_kref_com_example_foodrescueteam_data_remote_ProductDto thiz);
                  libkn_kref_com_example_foodrescueteam_data_remote_ProductDto (*copy)(libkn_kref_com_example_foodrescueteam_data_remote_ProductDto thiz, const char* name, const char* brand, const char* specification, const char* category, const char* imageUrl);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_data_remote_ProductDto thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_data_remote_ProductDto thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_data_remote_ProductDto thiz);
                } ProductDto;
                struct {
                  struct {
                    libkn_KType* (*_type)(void);
                    libkn_kref_com_example_foodrescueteam_data_remote_ProductParseResult_Found (*Found)(libkn_kref_com_example_foodrescueteam_data_remote_ProductDto product);
                    libkn_kref_com_example_foodrescueteam_data_remote_ProductDto (*get_product)(libkn_kref_com_example_foodrescueteam_data_remote_ProductParseResult_Found thiz);
                    libkn_kref_com_example_foodrescueteam_data_remote_ProductDto (*component1)(libkn_kref_com_example_foodrescueteam_data_remote_ProductParseResult_Found thiz);
                    libkn_kref_com_example_foodrescueteam_data_remote_ProductParseResult_Found (*copy)(libkn_kref_com_example_foodrescueteam_data_remote_ProductParseResult_Found thiz, libkn_kref_com_example_foodrescueteam_data_remote_ProductDto product);
                    libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_data_remote_ProductParseResult_Found thiz, libkn_kref_kotlin_Any other);
                    libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_data_remote_ProductParseResult_Found thiz);
                    const char* (*toString)(libkn_kref_com_example_foodrescueteam_data_remote_ProductParseResult_Found thiz);
                  } Found;
                  struct {
                    libkn_KType* (*_type)(void);
                    libkn_kref_com_example_foodrescueteam_data_remote_ProductParseResult_NotFound (*_instance)();
                    libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_data_remote_ProductParseResult_NotFound thiz, libkn_kref_kotlin_Any other);
                    libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_data_remote_ProductParseResult_NotFound thiz);
                    const char* (*toString)(libkn_kref_com_example_foodrescueteam_data_remote_ProductParseResult_NotFound thiz);
                  } NotFound;
                  struct {
                    libkn_KType* (*_type)(void);
                    libkn_kref_com_example_foodrescueteam_data_remote_ProductParseResult_Malformed (*_instance)();
                    libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_data_remote_ProductParseResult_Malformed thiz, libkn_kref_kotlin_Any other);
                    libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_data_remote_ProductParseResult_Malformed thiz);
                    const char* (*toString)(libkn_kref_com_example_foodrescueteam_data_remote_ProductParseResult_Malformed thiz);
                  } Malformed;
                  libkn_KType* (*_type)(void);
                } ProductParseResult;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_data_remote_OpenFoodFactsMapper (*_instance)();
                  libkn_kref_com_example_foodrescueteam_data_remote_ProductParseResult (*parseProductResponse)(libkn_kref_com_example_foodrescueteam_data_remote_OpenFoodFactsMapper thiz, const char* body);
                  const char* (*productUrl)(libkn_kref_com_example_foodrescueteam_data_remote_OpenFoodFactsMapper thiz, const char* barcode);
                } OpenFoodFactsMapper;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_data_remote_TheMealDbMapper (*_instance)();
                  const char* (*filterUrl)(libkn_kref_com_example_foodrescueteam_data_remote_TheMealDbMapper thiz, const char* ingredientKey);
                  const char* (*lookupUrl)(libkn_kref_com_example_foodrescueteam_data_remote_TheMealDbMapper thiz, const char* recipeId);
                  libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail (*markMatched)(libkn_kref_com_example_foodrescueteam_data_remote_TheMealDbMapper thiz, libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail detail, libkn_kref_kotlin_collections_Set matchedKeys);
                  libkn_kref_kotlin_collections_List (*parseFilterResponse)(libkn_kref_com_example_foodrescueteam_data_remote_TheMealDbMapper thiz, const char* body);
                  libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail (*parseLookupResponse)(libkn_kref_com_example_foodrescueteam_data_remote_TheMealDbMapper thiz, const char* body);
                } TheMealDbMapper;
              } remote;
              struct {
                struct {
                  struct {
                    libkn_KType* (*_type)(void);
                    libkn_kref_com_example_foodrescueteam_data_repository_OpResult_Success (*_instance)();
                    libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_data_repository_OpResult_Success thiz, libkn_kref_kotlin_Any other);
                    libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_data_repository_OpResult_Success thiz);
                    const char* (*toString)(libkn_kref_com_example_foodrescueteam_data_repository_OpResult_Success thiz);
                  } Success;
                  struct {
                    libkn_KType* (*_type)(void);
                    libkn_kref_com_example_foodrescueteam_data_repository_OpResult_Failure (*Failure)(const char* message);
                    const char* (*get_message)(libkn_kref_com_example_foodrescueteam_data_repository_OpResult_Failure thiz);
                    const char* (*component1)(libkn_kref_com_example_foodrescueteam_data_repository_OpResult_Failure thiz);
                    libkn_kref_com_example_foodrescueteam_data_repository_OpResult_Failure (*copy)(libkn_kref_com_example_foodrescueteam_data_repository_OpResult_Failure thiz, const char* message);
                    libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_data_repository_OpResult_Failure thiz, libkn_kref_kotlin_Any other);
                    libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_data_repository_OpResult_Failure thiz);
                    const char* (*toString)(libkn_kref_com_example_foodrescueteam_data_repository_OpResult_Failure thiz);
                  } Failure;
                  libkn_KType* (*_type)(void);
                } OpResult;
                struct {
                  struct {
                    libkn_KType* (*_type)(void);
                    libkn_kref_com_example_foodrescueteam_data_repository_CoreLoadResult_Ready (*Ready)(libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot snapshot);
                    libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot (*get_snapshot)(libkn_kref_com_example_foodrescueteam_data_repository_CoreLoadResult_Ready thiz);
                    libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot (*component1)(libkn_kref_com_example_foodrescueteam_data_repository_CoreLoadResult_Ready thiz);
                    libkn_kref_com_example_foodrescueteam_data_repository_CoreLoadResult_Ready (*copy)(libkn_kref_com_example_foodrescueteam_data_repository_CoreLoadResult_Ready thiz, libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot snapshot);
                    libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_data_repository_CoreLoadResult_Ready thiz, libkn_kref_kotlin_Any other);
                    libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_data_repository_CoreLoadResult_Ready thiz);
                    const char* (*toString)(libkn_kref_com_example_foodrescueteam_data_repository_CoreLoadResult_Ready thiz);
                  } Ready;
                  struct {
                    libkn_KType* (*_type)(void);
                    libkn_kref_com_example_foodrescueteam_data_repository_CoreLoadResult_RecoverableError (*RecoverableError)(const char* message);
                    const char* (*get_message)(libkn_kref_com_example_foodrescueteam_data_repository_CoreLoadResult_RecoverableError thiz);
                    const char* (*component1)(libkn_kref_com_example_foodrescueteam_data_repository_CoreLoadResult_RecoverableError thiz);
                    libkn_kref_com_example_foodrescueteam_data_repository_CoreLoadResult_RecoverableError (*copy)(libkn_kref_com_example_foodrescueteam_data_repository_CoreLoadResult_RecoverableError thiz, const char* message);
                    libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_data_repository_CoreLoadResult_RecoverableError thiz, libkn_kref_kotlin_Any other);
                    libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_data_repository_CoreLoadResult_RecoverableError thiz);
                    const char* (*toString)(libkn_kref_com_example_foodrescueteam_data_repository_CoreLoadResult_RecoverableError thiz);
                  } RecoverableError;
                  libkn_KType* (*_type)(void);
                } CoreLoadResult;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_data_repository_CoreRepository (*CoreRepository)(libkn_kref_com_example_foodrescueteam_platform_LocalStore localStore, libkn_kref_com_example_foodrescueteam_platform_DateProvider dateProvider, libkn_kref_com_example_foodrescueteam_platform_IdGenerator idGenerator);
                  libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot (*currentSnapshot)(libkn_kref_com_example_foodrescueteam_data_repository_CoreRepository thiz);
                  libkn_kref_com_example_foodrescueteam_domain_model_ProductMemory (*findProductMemory)(libkn_kref_com_example_foodrescueteam_data_repository_CoreRepository thiz, const char* barcode);
                } CoreRepository;
                struct {
                  struct {
                    libkn_KType* (*_type)(void);
                    libkn_kref_com_example_foodrescueteam_data_repository_ProductLookupResult_Success (*Success)(libkn_kref_com_example_foodrescueteam_data_remote_ProductDto product);
                    libkn_kref_com_example_foodrescueteam_data_remote_ProductDto (*get_product)(libkn_kref_com_example_foodrescueteam_data_repository_ProductLookupResult_Success thiz);
                    libkn_kref_com_example_foodrescueteam_data_remote_ProductDto (*component1)(libkn_kref_com_example_foodrescueteam_data_repository_ProductLookupResult_Success thiz);
                    libkn_kref_com_example_foodrescueteam_data_repository_ProductLookupResult_Success (*copy)(libkn_kref_com_example_foodrescueteam_data_repository_ProductLookupResult_Success thiz, libkn_kref_com_example_foodrescueteam_data_remote_ProductDto product);
                    libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_data_repository_ProductLookupResult_Success thiz, libkn_kref_kotlin_Any other);
                    libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_data_repository_ProductLookupResult_Success thiz);
                    const char* (*toString)(libkn_kref_com_example_foodrescueteam_data_repository_ProductLookupResult_Success thiz);
                  } Success;
                  struct {
                    libkn_KType* (*_type)(void);
                    libkn_kref_com_example_foodrescueteam_data_repository_ProductLookupResult_NotFound (*_instance)();
                    libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_data_repository_ProductLookupResult_NotFound thiz, libkn_kref_kotlin_Any other);
                    libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_data_repository_ProductLookupResult_NotFound thiz);
                    const char* (*toString)(libkn_kref_com_example_foodrescueteam_data_repository_ProductLookupResult_NotFound thiz);
                  } NotFound;
                  struct {
                    libkn_KType* (*_type)(void);
                    libkn_kref_com_example_foodrescueteam_data_repository_ProductLookupResult_NetworkError (*NetworkError)(const char* message);
                    const char* (*get_message)(libkn_kref_com_example_foodrescueteam_data_repository_ProductLookupResult_NetworkError thiz);
                    const char* (*component1)(libkn_kref_com_example_foodrescueteam_data_repository_ProductLookupResult_NetworkError thiz);
                    libkn_kref_com_example_foodrescueteam_data_repository_ProductLookupResult_NetworkError (*copy)(libkn_kref_com_example_foodrescueteam_data_repository_ProductLookupResult_NetworkError thiz, const char* message);
                    libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_data_repository_ProductLookupResult_NetworkError thiz, libkn_kref_kotlin_Any other);
                    libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_data_repository_ProductLookupResult_NetworkError thiz);
                    const char* (*toString)(libkn_kref_com_example_foodrescueteam_data_repository_ProductLookupResult_NetworkError thiz);
                  } NetworkError;
                  libkn_KType* (*_type)(void);
                } ProductLookupResult;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_data_repository_ProductRepository (*ProductRepository)(libkn_kref_com_example_foodrescueteam_platform_HttpEngine httpEngine, libkn_kref_com_example_foodrescueteam_data_repository_CoreRepository coreRepository, libkn_kref_com_example_foodrescueteam_platform_DateProvider dateProvider);
                  libkn_kref_com_example_foodrescueteam_domain_model_ProductSuggestion (*suggestionFor)(libkn_kref_com_example_foodrescueteam_data_repository_ProductRepository thiz, const char* barcode);
                } ProductRepository;
                struct {
                  struct {
                    libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcomeStatus (*get)(); /* enum entry for SUCCESS. */
                  } SUCCESS;
                  struct {
                    libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcomeStatus (*get)(); /* enum entry for PARTIAL_SUCCESS. */
                  } PARTIAL_SUCCESS;
                  struct {
                    libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcomeStatus (*get)(); /* enum entry for OFFLINE_CACHE. */
                  } OFFLINE_CACHE;
                  struct {
                    libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcomeStatus (*get)(); /* enum entry for FAILED. */
                  } FAILED;
                  libkn_KType* (*_type)(void);
                } PlanOutcomeStatus;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcome (*PlanOutcome)(libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcomeStatus status, libkn_kref_kotlin_collections_List recipes, libkn_kref_kotlin_collections_List failedFoodIds, libkn_kref_kotlin_collections_List failedFoodNames, libkn_kref_kotlin_Long cachedAt, libkn_kref_kotlin_collections_List ingredientKeys);
                  libkn_kref_kotlin_Long (*get_cachedAt)(libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcome thiz);
                  libkn_kref_kotlin_collections_List (*get_failedFoodIds)(libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcome thiz);
                  libkn_kref_kotlin_collections_List (*get_failedFoodNames)(libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcome thiz);
                  libkn_kref_kotlin_collections_List (*get_ingredientKeys)(libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcome thiz);
                  libkn_kref_kotlin_collections_List (*get_recipes)(libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcome thiz);
                  libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcomeStatus (*get_status)(libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcome thiz);
                  libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcomeStatus (*component1)(libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcome thiz);
                  libkn_kref_kotlin_collections_List (*component2)(libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcome thiz);
                  libkn_kref_kotlin_collections_List (*component3)(libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcome thiz);
                  libkn_kref_kotlin_collections_List (*component4)(libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcome thiz);
                  libkn_kref_kotlin_Long (*component5)(libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcome thiz);
                  libkn_kref_kotlin_collections_List (*component6)(libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcome thiz);
                  libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcome (*copy)(libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcome thiz, libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcomeStatus status, libkn_kref_kotlin_collections_List recipes, libkn_kref_kotlin_collections_List failedFoodIds, libkn_kref_kotlin_collections_List failedFoodNames, libkn_kref_kotlin_Long cachedAt, libkn_kref_kotlin_collections_List ingredientKeys);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcome thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcome thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_data_repository_PlanOutcome thiz);
                } PlanOutcome;
                struct {
                  struct {
                    libkn_KType* (*_type)(void);
                    libkn_kref_com_example_foodrescueteam_data_repository_DetailOutcome_Success (*Success)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail detail);
                    libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail (*get_detail)(libkn_kref_com_example_foodrescueteam_data_repository_DetailOutcome_Success thiz);
                    libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail (*component1)(libkn_kref_com_example_foodrescueteam_data_repository_DetailOutcome_Success thiz);
                    libkn_kref_com_example_foodrescueteam_data_repository_DetailOutcome_Success (*copy)(libkn_kref_com_example_foodrescueteam_data_repository_DetailOutcome_Success thiz, libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail detail);
                    libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_data_repository_DetailOutcome_Success thiz, libkn_kref_kotlin_Any other);
                    libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_data_repository_DetailOutcome_Success thiz);
                    const char* (*toString)(libkn_kref_com_example_foodrescueteam_data_repository_DetailOutcome_Success thiz);
                  } Success;
                  struct {
                    libkn_KType* (*_type)(void);
                    libkn_kref_com_example_foodrescueteam_data_repository_DetailOutcome_Failure (*Failure)(const char* message);
                    const char* (*get_message)(libkn_kref_com_example_foodrescueteam_data_repository_DetailOutcome_Failure thiz);
                    const char* (*component1)(libkn_kref_com_example_foodrescueteam_data_repository_DetailOutcome_Failure thiz);
                    libkn_kref_com_example_foodrescueteam_data_repository_DetailOutcome_Failure (*copy)(libkn_kref_com_example_foodrescueteam_data_repository_DetailOutcome_Failure thiz, const char* message);
                    libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_data_repository_DetailOutcome_Failure thiz, libkn_kref_kotlin_Any other);
                    libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_data_repository_DetailOutcome_Failure thiz);
                    const char* (*toString)(libkn_kref_com_example_foodrescueteam_data_repository_DetailOutcome_Failure thiz);
                  } Failure;
                  libkn_KType* (*_type)(void);
                } DetailOutcome;
                struct {
                  struct {
                    libkn_KType* (*_type)(void);
                    libkn_kref_com_example_foodrescueteam_data_repository_RecipeRepository_Companion (*_instance)();
                    libkn_kref_kotlin_collections_Map (*get_DEFAULT_HEADERS)(libkn_kref_com_example_foodrescueteam_data_repository_RecipeRepository_Companion thiz);
                    libkn_KLong (*get_NETWORK_TIMEOUT_MS)(libkn_kref_com_example_foodrescueteam_data_repository_RecipeRepository_Companion thiz);
                  } Companion;
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_data_repository_RecipeRepository (*RecipeRepository)(libkn_kref_com_example_foodrescueteam_platform_HttpEngine httpEngine, libkn_kref_com_example_foodrescueteam_platform_LocalStore localStore, libkn_kref_com_example_foodrescueteam_platform_DateProvider dateProvider);
                } RecipeRepository;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_data_repository_SettingsRepository (*SettingsRepository)(libkn_kref_com_example_foodrescueteam_data_repository_CoreRepository coreRepository, libkn_kref_com_example_foodrescueteam_data_repository_RecipeRepository recipeRepository, libkn_kref_com_example_foodrescueteam_data_repository_TranslationRepository translationRepository);
                } SettingsRepository;
                struct {
                  struct {
                    libkn_KType* (*_type)(void);
                    libkn_kref_com_example_foodrescueteam_data_repository_TranslationOutcome_Success (*Success)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeTranslation translation);
                    libkn_kref_com_example_foodrescueteam_domain_model_RecipeTranslation (*get_translation)(libkn_kref_com_example_foodrescueteam_data_repository_TranslationOutcome_Success thiz);
                    libkn_kref_com_example_foodrescueteam_domain_model_RecipeTranslation (*component1)(libkn_kref_com_example_foodrescueteam_data_repository_TranslationOutcome_Success thiz);
                    libkn_kref_com_example_foodrescueteam_data_repository_TranslationOutcome_Success (*copy)(libkn_kref_com_example_foodrescueteam_data_repository_TranslationOutcome_Success thiz, libkn_kref_com_example_foodrescueteam_domain_model_RecipeTranslation translation);
                    libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_data_repository_TranslationOutcome_Success thiz, libkn_kref_kotlin_Any other);
                    libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_data_repository_TranslationOutcome_Success thiz);
                    const char* (*toString)(libkn_kref_com_example_foodrescueteam_data_repository_TranslationOutcome_Success thiz);
                  } Success;
                  struct {
                    libkn_KType* (*_type)(void);
                    libkn_kref_com_example_foodrescueteam_data_repository_TranslationOutcome_Failure (*Failure)(const char* message);
                    const char* (*get_message)(libkn_kref_com_example_foodrescueteam_data_repository_TranslationOutcome_Failure thiz);
                    const char* (*component1)(libkn_kref_com_example_foodrescueteam_data_repository_TranslationOutcome_Failure thiz);
                    libkn_kref_com_example_foodrescueteam_data_repository_TranslationOutcome_Failure (*copy)(libkn_kref_com_example_foodrescueteam_data_repository_TranslationOutcome_Failure thiz, const char* message);
                    libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_data_repository_TranslationOutcome_Failure thiz, libkn_kref_kotlin_Any other);
                    libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_data_repository_TranslationOutcome_Failure thiz);
                    const char* (*toString)(libkn_kref_com_example_foodrescueteam_data_repository_TranslationOutcome_Failure thiz);
                  } Failure;
                  libkn_KType* (*_type)(void);
                } TranslationOutcome;
                struct {
                  struct {
                    libkn_KType* (*_type)(void);
                    libkn_kref_com_example_foodrescueteam_data_repository_TranslationRepository_Companion (*_instance)();
                    libkn_kref_kotlin_collections_Map (*get_DEFAULT_HEADERS)(libkn_kref_com_example_foodrescueteam_data_repository_TranslationRepository_Companion thiz);
                    libkn_KLong (*get_NETWORK_TIMEOUT_MS)(libkn_kref_com_example_foodrescueteam_data_repository_TranslationRepository_Companion thiz);
                  } Companion;
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_data_repository_TranslationRepository (*TranslationRepository)(libkn_kref_com_example_foodrescueteam_platform_HttpEngine httpEngine, libkn_kref_com_example_foodrescueteam_platform_LocalStore localStore, libkn_kref_com_example_foodrescueteam_platform_DateProvider dateProvider);
                } TranslationRepository;
              } repository;
              libkn_kref_com_example_foodrescueteam_data_JsonValue_Obj (*jsonObj)(libkn_kref_kotlin_Array fields);
            } data;
            struct {
              struct {
                struct {
                  struct {
                    libkn_kref_com_example_foodrescueteam_domain_model_StorageLocation (*get)(); /* enum entry for REFRIGERATED. */
                  } REFRIGERATED;
                  struct {
                    libkn_kref_com_example_foodrescueteam_domain_model_StorageLocation (*get)(); /* enum entry for FROZEN. */
                  } FROZEN;
                  struct {
                    libkn_kref_com_example_foodrescueteam_domain_model_StorageLocation (*get)(); /* enum entry for ROOM_TEMP. */
                  } ROOM_TEMP;
                  libkn_KType* (*_type)(void);
                  const char* (*get_emoji)(libkn_kref_com_example_foodrescueteam_domain_model_StorageLocation thiz);
                  const char* (*get_label)(libkn_kref_com_example_foodrescueteam_domain_model_StorageLocation thiz);
                } StorageLocation;
                struct {
                  struct {
                    libkn_kref_com_example_foodrescueteam_domain_model_FoodStatus (*get)(); /* enum entry for IN_STOCK. */
                  } IN_STOCK;
                  struct {
                    libkn_kref_com_example_foodrescueteam_domain_model_FoodStatus (*get)(); /* enum entry for RESCUED. */
                  } RESCUED;
                  struct {
                    libkn_kref_com_example_foodrescueteam_domain_model_FoodStatus (*get)(); /* enum entry for DISCARDED. */
                  } DISCARDED;
                  libkn_KType* (*_type)(void);
                  const char* (*get_label)(libkn_kref_com_example_foodrescueteam_domain_model_FoodStatus thiz);
                } FoodStatus;
                struct {
                  struct {
                    libkn_kref_com_example_foodrescueteam_domain_model_FoodSource (*get)(); /* enum entry for MANUAL. */
                  } MANUAL;
                  struct {
                    libkn_kref_com_example_foodrescueteam_domain_model_FoodSource (*get)(); /* enum entry for BARCODE. */
                  } BARCODE;
                  libkn_KType* (*_type)(void);
                  const char* (*get_label)(libkn_kref_com_example_foodrescueteam_domain_model_FoodSource thiz);
                } FoodSource;
                struct {
                  struct {
                    libkn_kref_com_example_foodrescueteam_domain_model_RecordAction (*get)(); /* enum entry for RESCUED. */
                  } RESCUED;
                  struct {
                    libkn_kref_com_example_foodrescueteam_domain_model_RecordAction (*get)(); /* enum entry for DISCARDED. */
                  } DISCARDED;
                  libkn_KType* (*_type)(void);
                  const char* (*get_label)(libkn_kref_com_example_foodrescueteam_domain_model_RecordAction thiz);
                } RecordAction;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_model_FoodItem (*FoodItem)(const char* id, const char* name, const char* category, libkn_KDouble quantity, const char* unit, libkn_kref_com_example_foodrescueteam_domain_model_StorageLocation location, libkn_KLong expiryEpochDay, const char* barcode, const char* imageUrl, libkn_kref_com_example_foodrescueteam_domain_model_FoodStatus status, libkn_kref_com_example_foodrescueteam_domain_model_FoodSource source, libkn_KLong createdAt);
                  const char* (*get_barcode)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem thiz);
                  const char* (*get_category)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem thiz);
                  libkn_KLong (*get_createdAt)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem thiz);
                  libkn_KLong (*get_expiryEpochDay)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem thiz);
                  const char* (*get_id)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem thiz);
                  const char* (*get_imageUrl)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem thiz);
                  libkn_kref_com_example_foodrescueteam_domain_model_StorageLocation (*get_location)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem thiz);
                  const char* (*get_name)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem thiz);
                  libkn_KDouble (*get_quantity)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem thiz);
                  libkn_kref_com_example_foodrescueteam_domain_model_FoodSource (*get_source)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem thiz);
                  libkn_kref_com_example_foodrescueteam_domain_model_FoodStatus (*get_status)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem thiz);
                  const char* (*get_unit)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem thiz);
                  const char* (*component1)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem thiz);
                  libkn_kref_com_example_foodrescueteam_domain_model_FoodStatus (*component10)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem thiz);
                  libkn_kref_com_example_foodrescueteam_domain_model_FoodSource (*component11)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem thiz);
                  libkn_KLong (*component12)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem thiz);
                  const char* (*component2)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem thiz);
                  const char* (*component3)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem thiz);
                  libkn_KDouble (*component4)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem thiz);
                  const char* (*component5)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem thiz);
                  libkn_kref_com_example_foodrescueteam_domain_model_StorageLocation (*component6)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem thiz);
                  libkn_KLong (*component7)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem thiz);
                  const char* (*component8)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem thiz);
                  const char* (*component9)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem thiz);
                  libkn_kref_com_example_foodrescueteam_domain_model_FoodItem (*copy)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem thiz, const char* id, const char* name, const char* category, libkn_KDouble quantity, const char* unit, libkn_kref_com_example_foodrescueteam_domain_model_StorageLocation location, libkn_KLong expiryEpochDay, const char* barcode, const char* imageUrl, libkn_kref_com_example_foodrescueteam_domain_model_FoodStatus status, libkn_kref_com_example_foodrescueteam_domain_model_FoodSource source, libkn_KLong createdAt);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem thiz);
                } FoodItem;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_model_ProductMemory (*ProductMemory)(const char* barcode, const char* name, const char* brand, const char* specification, const char* category, const char* imageUrl, libkn_KInt shelfLifeDays, libkn_KLong updatedAt);
                  const char* (*get_barcode)(libkn_kref_com_example_foodrescueteam_domain_model_ProductMemory thiz);
                  const char* (*get_brand)(libkn_kref_com_example_foodrescueteam_domain_model_ProductMemory thiz);
                  const char* (*get_category)(libkn_kref_com_example_foodrescueteam_domain_model_ProductMemory thiz);
                  const char* (*get_imageUrl)(libkn_kref_com_example_foodrescueteam_domain_model_ProductMemory thiz);
                  const char* (*get_name)(libkn_kref_com_example_foodrescueteam_domain_model_ProductMemory thiz);
                  libkn_KInt (*get_shelfLifeDays)(libkn_kref_com_example_foodrescueteam_domain_model_ProductMemory thiz);
                  const char* (*get_specification)(libkn_kref_com_example_foodrescueteam_domain_model_ProductMemory thiz);
                  libkn_KLong (*get_updatedAt)(libkn_kref_com_example_foodrescueteam_domain_model_ProductMemory thiz);
                  const char* (*component1)(libkn_kref_com_example_foodrescueteam_domain_model_ProductMemory thiz);
                  const char* (*component2)(libkn_kref_com_example_foodrescueteam_domain_model_ProductMemory thiz);
                  const char* (*component3)(libkn_kref_com_example_foodrescueteam_domain_model_ProductMemory thiz);
                  const char* (*component4)(libkn_kref_com_example_foodrescueteam_domain_model_ProductMemory thiz);
                  const char* (*component5)(libkn_kref_com_example_foodrescueteam_domain_model_ProductMemory thiz);
                  const char* (*component6)(libkn_kref_com_example_foodrescueteam_domain_model_ProductMemory thiz);
                  libkn_KInt (*component7)(libkn_kref_com_example_foodrescueteam_domain_model_ProductMemory thiz);
                  libkn_KLong (*component8)(libkn_kref_com_example_foodrescueteam_domain_model_ProductMemory thiz);
                  libkn_kref_com_example_foodrescueteam_domain_model_ProductMemory (*copy)(libkn_kref_com_example_foodrescueteam_domain_model_ProductMemory thiz, const char* barcode, const char* name, const char* brand, const char* specification, const char* category, const char* imageUrl, libkn_KInt shelfLifeDays, libkn_KLong updatedAt);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_domain_model_ProductMemory thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_domain_model_ProductMemory thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_domain_model_ProductMemory thiz);
                } ProductMemory;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_model_RescueRecord (*RescueRecord)(const char* id, const char* foodId, const char* foodName, libkn_kref_com_example_foodrescueteam_domain_model_RecordAction action, const char* recipeId, const char* recipeName, libkn_KLong processedAt);
                  libkn_kref_com_example_foodrescueteam_domain_model_RecordAction (*get_action)(libkn_kref_com_example_foodrescueteam_domain_model_RescueRecord thiz);
                  const char* (*get_foodId)(libkn_kref_com_example_foodrescueteam_domain_model_RescueRecord thiz);
                  const char* (*get_foodName)(libkn_kref_com_example_foodrescueteam_domain_model_RescueRecord thiz);
                  const char* (*get_id)(libkn_kref_com_example_foodrescueteam_domain_model_RescueRecord thiz);
                  libkn_KLong (*get_processedAt)(libkn_kref_com_example_foodrescueteam_domain_model_RescueRecord thiz);
                  const char* (*get_recipeId)(libkn_kref_com_example_foodrescueteam_domain_model_RescueRecord thiz);
                  const char* (*get_recipeName)(libkn_kref_com_example_foodrescueteam_domain_model_RescueRecord thiz);
                  const char* (*component1)(libkn_kref_com_example_foodrescueteam_domain_model_RescueRecord thiz);
                  const char* (*component2)(libkn_kref_com_example_foodrescueteam_domain_model_RescueRecord thiz);
                  const char* (*component3)(libkn_kref_com_example_foodrescueteam_domain_model_RescueRecord thiz);
                  libkn_kref_com_example_foodrescueteam_domain_model_RecordAction (*component4)(libkn_kref_com_example_foodrescueteam_domain_model_RescueRecord thiz);
                  const char* (*component5)(libkn_kref_com_example_foodrescueteam_domain_model_RescueRecord thiz);
                  const char* (*component6)(libkn_kref_com_example_foodrescueteam_domain_model_RescueRecord thiz);
                  libkn_KLong (*component7)(libkn_kref_com_example_foodrescueteam_domain_model_RescueRecord thiz);
                  libkn_kref_com_example_foodrescueteam_domain_model_RescueRecord (*copy)(libkn_kref_com_example_foodrescueteam_domain_model_RescueRecord thiz, const char* id, const char* foodId, const char* foodName, libkn_kref_com_example_foodrescueteam_domain_model_RecordAction action, const char* recipeId, const char* recipeName, libkn_KLong processedAt);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_domain_model_RescueRecord thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_domain_model_RescueRecord thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_domain_model_RescueRecord thiz);
                } RescueRecord;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_model_RecipeSummary (*RecipeSummary)(const char* id, const char* name, const char* imageUrl, const char* category, libkn_kref_kotlin_collections_List matchedFoodIds, libkn_kref_kotlin_collections_List matchedFoodNames, libkn_kref_kotlin_collections_List matchedIngredientKeys, libkn_KInt urgencyScore);
                  const char* (*get_category)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeSummary thiz);
                  const char* (*get_id)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeSummary thiz);
                  const char* (*get_imageUrl)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeSummary thiz);
                  libkn_kref_kotlin_collections_List (*get_matchedFoodIds)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeSummary thiz);
                  libkn_kref_kotlin_collections_List (*get_matchedFoodNames)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeSummary thiz);
                  libkn_kref_kotlin_collections_List (*get_matchedIngredientKeys)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeSummary thiz);
                  const char* (*get_name)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeSummary thiz);
                  libkn_KInt (*get_urgencyScore)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeSummary thiz);
                  const char* (*component1)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeSummary thiz);
                  const char* (*component2)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeSummary thiz);
                  const char* (*component3)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeSummary thiz);
                  const char* (*component4)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeSummary thiz);
                  libkn_kref_kotlin_collections_List (*component5)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeSummary thiz);
                  libkn_kref_kotlin_collections_List (*component6)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeSummary thiz);
                  libkn_kref_kotlin_collections_List (*component7)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeSummary thiz);
                  libkn_KInt (*component8)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeSummary thiz);
                  libkn_kref_com_example_foodrescueteam_domain_model_RecipeSummary (*copy)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeSummary thiz, const char* id, const char* name, const char* imageUrl, const char* category, libkn_kref_kotlin_collections_List matchedFoodIds, libkn_kref_kotlin_collections_List matchedFoodNames, libkn_kref_kotlin_collections_List matchedIngredientKeys, libkn_KInt urgencyScore);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeSummary thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeSummary thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeSummary thiz);
                } RecipeSummary;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_model_RecipeIngredient (*RecipeIngredient)(const char* name, const char* measure, libkn_KBoolean matched);
                  libkn_KBoolean (*get_matched)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeIngredient thiz);
                  const char* (*get_measure)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeIngredient thiz);
                  const char* (*get_name)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeIngredient thiz);
                  const char* (*component1)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeIngredient thiz);
                  const char* (*component2)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeIngredient thiz);
                  libkn_KBoolean (*component3)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeIngredient thiz);
                  libkn_kref_com_example_foodrescueteam_domain_model_RecipeIngredient (*copy)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeIngredient thiz, const char* name, const char* measure, libkn_KBoolean matched);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeIngredient thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeIngredient thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeIngredient thiz);
                } RecipeIngredient;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail (*RecipeDetail)(const char* id, const char* name, const char* imageUrl, const char* category, const char* area, const char* instructions, libkn_kref_kotlin_collections_List ingredients);
                  const char* (*get_area)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail thiz);
                  const char* (*get_category)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail thiz);
                  const char* (*get_id)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail thiz);
                  const char* (*get_imageUrl)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail thiz);
                  libkn_kref_kotlin_collections_List (*get_ingredients)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail thiz);
                  const char* (*get_instructions)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail thiz);
                  const char* (*get_name)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail thiz);
                  const char* (*component1)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail thiz);
                  const char* (*component2)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail thiz);
                  const char* (*component3)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail thiz);
                  const char* (*component4)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail thiz);
                  const char* (*component5)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail thiz);
                  const char* (*component6)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail thiz);
                  libkn_kref_kotlin_collections_List (*component7)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail thiz);
                  libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail (*copy)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail thiz, const char* id, const char* name, const char* imageUrl, const char* category, const char* area, const char* instructions, libkn_kref_kotlin_collections_List ingredients);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail thiz);
                } RecipeDetail;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_model_RecipeTranslation (*RecipeTranslation)(const char* recipeId, const char* title, libkn_kref_kotlin_collections_List steps, libkn_kref_kotlin_collections_List ingredientNames, libkn_kref_kotlin_collections_List ingredientMeasures, libkn_KLong translatedAt);
                  libkn_kref_kotlin_collections_List (*get_ingredientMeasures)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeTranslation thiz);
                  libkn_kref_kotlin_collections_List (*get_ingredientNames)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeTranslation thiz);
                  const char* (*get_recipeId)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeTranslation thiz);
                  libkn_kref_kotlin_collections_List (*get_steps)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeTranslation thiz);
                  const char* (*get_title)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeTranslation thiz);
                  libkn_KLong (*get_translatedAt)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeTranslation thiz);
                  const char* (*component1)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeTranslation thiz);
                  const char* (*component2)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeTranslation thiz);
                  libkn_kref_kotlin_collections_List (*component3)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeTranslation thiz);
                  libkn_kref_kotlin_collections_List (*component4)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeTranslation thiz);
                  libkn_kref_kotlin_collections_List (*component5)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeTranslation thiz);
                  libkn_KLong (*component6)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeTranslation thiz);
                  libkn_kref_com_example_foodrescueteam_domain_model_RecipeTranslation (*copy)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeTranslation thiz, const char* recipeId, const char* title, libkn_kref_kotlin_collections_List steps, libkn_kref_kotlin_collections_List ingredientNames, libkn_kref_kotlin_collections_List ingredientMeasures, libkn_KLong translatedAt);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeTranslation thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeTranslation thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeTranslation thiz);
                } RecipeTranslation;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_model_RecipeCache (*RecipeCache)(libkn_kref_kotlin_collections_List ingredientKeys, libkn_kref_kotlin_collections_List recipes, libkn_KLong cachedAt);
                  libkn_KLong (*get_cachedAt)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeCache thiz);
                  libkn_kref_kotlin_collections_List (*get_ingredientKeys)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeCache thiz);
                  libkn_kref_kotlin_collections_List (*get_recipes)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeCache thiz);
                  libkn_kref_kotlin_collections_List (*component1)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeCache thiz);
                  libkn_kref_kotlin_collections_List (*component2)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeCache thiz);
                  libkn_KLong (*component3)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeCache thiz);
                  libkn_kref_com_example_foodrescueteam_domain_model_RecipeCache (*copy)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeCache thiz, libkn_kref_kotlin_collections_List ingredientKeys, libkn_kref_kotlin_collections_List recipes, libkn_KLong cachedAt);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeCache thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeCache thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeCache thiz);
                } RecipeCache;
                struct {
                  struct {
                    libkn_KType* (*_type)(void);
                    libkn_kref_com_example_foodrescueteam_domain_model_UserSettings_Companion (*_instance)();
                    libkn_KInt (*get_DEFAULT_EXPIRY_THRESHOLD_DAYS)(libkn_kref_com_example_foodrescueteam_domain_model_UserSettings_Companion thiz);
                    libkn_KInt (*get_MAX_EXPIRY_THRESHOLD_DAYS)(libkn_kref_com_example_foodrescueteam_domain_model_UserSettings_Companion thiz);
                    libkn_KInt (*get_MIN_EXPIRY_THRESHOLD_DAYS)(libkn_kref_com_example_foodrescueteam_domain_model_UserSettings_Companion thiz);
                  } Companion;
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_model_UserSettings (*UserSettings)(libkn_KInt expiryThresholdDays);
                  libkn_KInt (*get_expiryThresholdDays)(libkn_kref_com_example_foodrescueteam_domain_model_UserSettings thiz);
                  libkn_KInt (*component1)(libkn_kref_com_example_foodrescueteam_domain_model_UserSettings thiz);
                  libkn_kref_com_example_foodrescueteam_domain_model_UserSettings (*copy)(libkn_kref_com_example_foodrescueteam_domain_model_UserSettings thiz, libkn_KInt expiryThresholdDays);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_domain_model_UserSettings thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_domain_model_UserSettings thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_domain_model_UserSettings thiz);
                } UserSettings;
                struct {
                  struct {
                    libkn_kref_com_example_foodrescueteam_domain_model_QueryStatus (*get)(); /* enum entry for WAITING. */
                  } WAITING;
                  struct {
                    libkn_kref_com_example_foodrescueteam_domain_model_QueryStatus (*get)(); /* enum entry for LOADING. */
                  } LOADING;
                  struct {
                    libkn_kref_com_example_foodrescueteam_domain_model_QueryStatus (*get)(); /* enum entry for SUCCESS. */
                  } SUCCESS;
                  struct {
                    libkn_kref_com_example_foodrescueteam_domain_model_QueryStatus (*get)(); /* enum entry for FAILED. */
                  } FAILED;
                  libkn_KType* (*_type)(void);
                } QueryStatus;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_model_ProductSuggestion (*ProductSuggestion)(const char* barcode, const char* name, libkn_KInt shelfLifeDays, libkn_KLong suggestedEpochDay);
                  const char* (*get_barcode)(libkn_kref_com_example_foodrescueteam_domain_model_ProductSuggestion thiz);
                  const char* (*get_name)(libkn_kref_com_example_foodrescueteam_domain_model_ProductSuggestion thiz);
                  libkn_KInt (*get_shelfLifeDays)(libkn_kref_com_example_foodrescueteam_domain_model_ProductSuggestion thiz);
                  libkn_KLong (*get_suggestedEpochDay)(libkn_kref_com_example_foodrescueteam_domain_model_ProductSuggestion thiz);
                  const char* (*component1)(libkn_kref_com_example_foodrescueteam_domain_model_ProductSuggestion thiz);
                  const char* (*component2)(libkn_kref_com_example_foodrescueteam_domain_model_ProductSuggestion thiz);
                  libkn_KInt (*component3)(libkn_kref_com_example_foodrescueteam_domain_model_ProductSuggestion thiz);
                  libkn_KLong (*component4)(libkn_kref_com_example_foodrescueteam_domain_model_ProductSuggestion thiz);
                  libkn_kref_com_example_foodrescueteam_domain_model_ProductSuggestion (*copy)(libkn_kref_com_example_foodrescueteam_domain_model_ProductSuggestion thiz, const char* barcode, const char* name, libkn_KInt shelfLifeDays, libkn_KLong suggestedEpochDay);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_domain_model_ProductSuggestion thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_domain_model_ProductSuggestion thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_domain_model_ProductSuggestion thiz);
                } ProductSuggestion;
                struct {
                  struct {
                    libkn_KType* (*_type)(void);
                    libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot_Companion (*_instance)();
                    libkn_KInt (*get_CURRENT_SCHEMA_VERSION)(libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot_Companion thiz);
                    libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot (*get_EMPTY)(libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot_Companion thiz);
                  } Companion;
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot (*AppSnapshot)(libkn_KInt schemaVersion, libkn_kref_kotlin_collections_List foods, libkn_kref_kotlin_collections_List productMemories, libkn_kref_kotlin_collections_List rescueRecords, libkn_kref_com_example_foodrescueteam_domain_model_UserSettings settings);
                  libkn_kref_kotlin_collections_List (*get_foods)(libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot thiz);
                  libkn_kref_kotlin_collections_List (*get_productMemories)(libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot thiz);
                  libkn_kref_kotlin_collections_List (*get_rescueRecords)(libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot thiz);
                  libkn_KInt (*get_schemaVersion)(libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot thiz);
                  libkn_kref_com_example_foodrescueteam_domain_model_UserSettings (*get_settings)(libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot thiz);
                  libkn_KInt (*component1)(libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot thiz);
                  libkn_kref_kotlin_collections_List (*component2)(libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot thiz);
                  libkn_kref_kotlin_collections_List (*component3)(libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot thiz);
                  libkn_kref_kotlin_collections_List (*component4)(libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot thiz);
                  libkn_kref_com_example_foodrescueteam_domain_model_UserSettings (*component5)(libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot thiz);
                  libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot (*copy)(libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot thiz, libkn_KInt schemaVersion, libkn_kref_kotlin_collections_List foods, libkn_kref_kotlin_collections_List productMemories, libkn_kref_kotlin_collections_List rescueRecords, libkn_kref_com_example_foodrescueteam_domain_model_UserSettings settings);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_domain_model_AppSnapshot thiz);
                } AppSnapshot;
              } model;
              struct {
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_rules_CivilDate (*CivilDate)(libkn_KInt year, libkn_KInt month, libkn_KInt day);
                  libkn_KInt (*get_day)(libkn_kref_com_example_foodrescueteam_domain_rules_CivilDate thiz);
                  libkn_KInt (*get_month)(libkn_kref_com_example_foodrescueteam_domain_rules_CivilDate thiz);
                  libkn_KInt (*get_year)(libkn_kref_com_example_foodrescueteam_domain_rules_CivilDate thiz);
                  libkn_KInt (*component1)(libkn_kref_com_example_foodrescueteam_domain_rules_CivilDate thiz);
                  libkn_KInt (*component2)(libkn_kref_com_example_foodrescueteam_domain_rules_CivilDate thiz);
                  libkn_KInt (*component3)(libkn_kref_com_example_foodrescueteam_domain_rules_CivilDate thiz);
                  libkn_kref_com_example_foodrescueteam_domain_rules_CivilDate (*copy)(libkn_kref_com_example_foodrescueteam_domain_rules_CivilDate thiz, libkn_KInt year, libkn_KInt month, libkn_KInt day);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_domain_rules_CivilDate thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_domain_rules_CivilDate thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_domain_rules_CivilDate thiz);
                } CivilDate;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_rules_DateMath (*_instance)();
                  libkn_kref_com_example_foodrescueteam_domain_rules_CivilDate (*civilFromDays)(libkn_kref_com_example_foodrescueteam_domain_rules_DateMath thiz, libkn_KLong epochDay);
                  libkn_KInt (*dayOfWeek)(libkn_kref_com_example_foodrescueteam_domain_rules_DateMath thiz, libkn_KLong epochDay);
                  libkn_KLong (*daysFromCivil)(libkn_kref_com_example_foodrescueteam_domain_rules_DateMath thiz, libkn_KInt year, libkn_KInt month, libkn_KInt day);
                  libkn_KInt (*daysInMonth)(libkn_kref_com_example_foodrescueteam_domain_rules_DateMath thiz, libkn_KInt year, libkn_KInt month);
                  libkn_KLong (*floorDiv)(libkn_kref_com_example_foodrescueteam_domain_rules_DateMath thiz, libkn_KLong a, libkn_KLong b);
                  libkn_KLong (*floorMod)(libkn_kref_com_example_foodrescueteam_domain_rules_DateMath thiz, libkn_KLong a, libkn_KLong b);
                  const char* (*formatDate)(libkn_kref_com_example_foodrescueteam_domain_rules_DateMath thiz, libkn_KLong epochDay);
                  const char* (*formatShortDate)(libkn_kref_com_example_foodrescueteam_domain_rules_DateMath thiz, libkn_KLong epochDay);
                  const char* (*formatYearMonth)(libkn_kref_com_example_foodrescueteam_domain_rules_DateMath thiz, libkn_KInt year, libkn_KInt month);
                  libkn_KBoolean (*isLeapYear)(libkn_kref_com_example_foodrescueteam_domain_rules_DateMath thiz, libkn_KInt year);
                  const char* (*pad2)(libkn_kref_com_example_foodrescueteam_domain_rules_DateMath thiz, libkn_KInt v);
                  const char* (*weekdayLabel)(libkn_kref_com_example_foodrescueteam_domain_rules_DateMath thiz, libkn_KLong epochDay);
                } DateMath;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_rules_DateLabels (*_instance)();
                  libkn_KLong (*get_MILLIS_PER_DAY)(libkn_kref_com_example_foodrescueteam_domain_rules_DateLabels thiz);
                } DateLabels;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_rules_DemoData (*_instance)();
                  libkn_kref_kotlin_collections_List (*buildDemoFoods)(libkn_kref_com_example_foodrescueteam_domain_rules_DemoData thiz, libkn_KLong todayEpochDay, libkn_KLong nowMillis, libkn_kref_kotlin_Function0 newId);
                } DemoData;
                struct {
                  struct {
                    libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryGroup (*get)(); /* enum entry for EXPIRED. */
                  } EXPIRED;
                  struct {
                    libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryGroup (*get)(); /* enum entry for TODAY. */
                  } TODAY;
                  struct {
                    libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryGroup (*get)(); /* enum entry for WITHIN_3_DAYS. */
                  } WITHIN_3_DAYS;
                  struct {
                    libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryGroup (*get)(); /* enum entry for WITHIN_WEEK. */
                  } WITHIN_WEEK;
                  struct {
                    libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryGroup (*get)(); /* enum entry for SAFE. */
                  } SAFE;
                  libkn_KType* (*_type)(void);
                  const char* (*get_label)(libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryGroup thiz);
                  const char* (*get_subtitle)(libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryGroup thiz);
                } ExpiryGroup;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_rules_RescueCandidate (*RescueCandidate)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem food, libkn_KLong daysLeft, const char* ingredientKey, const char* ingredientLabel, libkn_KInt urgencyWeight);
                  libkn_KLong (*get_daysLeft)(libkn_kref_com_example_foodrescueteam_domain_rules_RescueCandidate thiz);
                  libkn_kref_com_example_foodrescueteam_domain_model_FoodItem (*get_food)(libkn_kref_com_example_foodrescueteam_domain_rules_RescueCandidate thiz);
                  const char* (*get_ingredientKey)(libkn_kref_com_example_foodrescueteam_domain_rules_RescueCandidate thiz);
                  const char* (*get_ingredientLabel)(libkn_kref_com_example_foodrescueteam_domain_rules_RescueCandidate thiz);
                  libkn_KInt (*get_urgencyWeight)(libkn_kref_com_example_foodrescueteam_domain_rules_RescueCandidate thiz);
                  libkn_kref_com_example_foodrescueteam_domain_model_FoodItem (*component1)(libkn_kref_com_example_foodrescueteam_domain_rules_RescueCandidate thiz);
                  libkn_KLong (*component2)(libkn_kref_com_example_foodrescueteam_domain_rules_RescueCandidate thiz);
                  const char* (*component3)(libkn_kref_com_example_foodrescueteam_domain_rules_RescueCandidate thiz);
                  const char* (*component4)(libkn_kref_com_example_foodrescueteam_domain_rules_RescueCandidate thiz);
                  libkn_KInt (*component5)(libkn_kref_com_example_foodrescueteam_domain_rules_RescueCandidate thiz);
                  libkn_kref_com_example_foodrescueteam_domain_rules_RescueCandidate (*copy)(libkn_kref_com_example_foodrescueteam_domain_rules_RescueCandidate thiz, libkn_kref_com_example_foodrescueteam_domain_model_FoodItem food, libkn_KLong daysLeft, const char* ingredientKey, const char* ingredientLabel, libkn_KInt urgencyWeight);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_domain_rules_RescueCandidate thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_domain_rules_RescueCandidate thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_domain_rules_RescueCandidate thiz);
                } RescueCandidate;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryRules (*_instance)();
                  const char* (*countdownText)(libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryRules thiz, libkn_KLong daysLeft);
                  libkn_KLong (*daysLeft)(libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryRules thiz, libkn_KLong expiryEpochDay, libkn_KLong todayEpochDay);
                  libkn_KInt (*expiredCount)(libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryRules thiz, libkn_kref_kotlin_collections_List foods, libkn_KLong todayEpochDay);
                  libkn_kref_kotlin_collections_List (*expiredInStock)(libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryRules thiz, libkn_kref_kotlin_collections_List foods, libkn_KLong todayEpochDay);
                  libkn_kref_kotlin_collections_List (*groupInStock)(libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryRules thiz, libkn_kref_kotlin_collections_List foods, libkn_KLong todayEpochDay, libkn_kref_com_example_foodrescueteam_domain_model_StorageLocation locationFilter);
                  libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryGroup (*groupOf)(libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryRules thiz, libkn_KLong daysLeft);
                  libkn_kref_kotlin_collections_List (*rescueCandidates)(libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryRules thiz, libkn_kref_kotlin_collections_List foods, libkn_KLong todayEpochDay, libkn_KInt thresholdDays);
                  libkn_KInt (*todayExpiringCount)(libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryRules thiz, libkn_kref_kotlin_collections_List foods, libkn_KLong todayEpochDay);
                  libkn_kref_kotlin_collections_List (*unmappedNearExpiry)(libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryRules thiz, libkn_kref_kotlin_collections_List foods, libkn_KLong todayEpochDay, libkn_KInt thresholdDays);
                } ExpiryRules;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_rules_IngredientMapping (*IngredientMapping)(const char* chineseName, const char* englishName, const char* category);
                  const char* (*get_category)(libkn_kref_com_example_foodrescueteam_domain_rules_IngredientMapping thiz);
                  const char* (*get_chineseName)(libkn_kref_com_example_foodrescueteam_domain_rules_IngredientMapping thiz);
                  const char* (*get_englishName)(libkn_kref_com_example_foodrescueteam_domain_rules_IngredientMapping thiz);
                  const char* (*get_lookupKey)(libkn_kref_com_example_foodrescueteam_domain_rules_IngredientMapping thiz);
                  const char* (*component1)(libkn_kref_com_example_foodrescueteam_domain_rules_IngredientMapping thiz);
                  const char* (*component2)(libkn_kref_com_example_foodrescueteam_domain_rules_IngredientMapping thiz);
                  const char* (*component3)(libkn_kref_com_example_foodrescueteam_domain_rules_IngredientMapping thiz);
                  libkn_kref_com_example_foodrescueteam_domain_rules_IngredientMapping (*copy)(libkn_kref_com_example_foodrescueteam_domain_rules_IngredientMapping thiz, const char* chineseName, const char* englishName, const char* category);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_domain_rules_IngredientMapping thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_domain_rules_IngredientMapping thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_domain_rules_IngredientMapping thiz);
                } IngredientMapping;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_rules_IngredientCatalog (*_instance)();
                  libkn_kref_kotlin_collections_List (*get_mappings)(libkn_kref_com_example_foodrescueteam_domain_rules_IngredientCatalog thiz);
                  libkn_kref_kotlin_collections_List (*get_quickFoodNames)(libkn_kref_com_example_foodrescueteam_domain_rules_IngredientCatalog thiz);
                  const char* (*emojiForCategory)(libkn_kref_com_example_foodrescueteam_domain_rules_IngredientCatalog thiz, const char* category);
                  const char* (*emojiForName)(libkn_kref_com_example_foodrescueteam_domain_rules_IngredientCatalog thiz, const char* rawName);
                  libkn_kref_com_example_foodrescueteam_domain_rules_IngredientMapping (*findByName)(libkn_kref_com_example_foodrescueteam_domain_rules_IngredientCatalog thiz, const char* rawName);
                  libkn_KBoolean (*isMapped)(libkn_kref_com_example_foodrescueteam_domain_rules_IngredientCatalog thiz, const char* rawName);
                  const char* (*normalizeName)(libkn_kref_com_example_foodrescueteam_domain_rules_IngredientCatalog thiz, const char* raw);
                } IngredientCatalog;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_rules_CategoryClassifier (*_instance)();
                  const char* (*of)(libkn_kref_com_example_foodrescueteam_domain_rules_CategoryClassifier thiz, const char* rawName);
                } CategoryClassifier;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_rules_FetchedMeal (*FetchedMeal)(const char* id, const char* name, const char* imageUrl, const char* category);
                  const char* (*get_category)(libkn_kref_com_example_foodrescueteam_domain_rules_FetchedMeal thiz);
                  const char* (*get_id)(libkn_kref_com_example_foodrescueteam_domain_rules_FetchedMeal thiz);
                  const char* (*get_imageUrl)(libkn_kref_com_example_foodrescueteam_domain_rules_FetchedMeal thiz);
                  const char* (*get_name)(libkn_kref_com_example_foodrescueteam_domain_rules_FetchedMeal thiz);
                  const char* (*component1)(libkn_kref_com_example_foodrescueteam_domain_rules_FetchedMeal thiz);
                  const char* (*component2)(libkn_kref_com_example_foodrescueteam_domain_rules_FetchedMeal thiz);
                  const char* (*component3)(libkn_kref_com_example_foodrescueteam_domain_rules_FetchedMeal thiz);
                  const char* (*component4)(libkn_kref_com_example_foodrescueteam_domain_rules_FetchedMeal thiz);
                  libkn_kref_com_example_foodrescueteam_domain_rules_FetchedMeal (*copy)(libkn_kref_com_example_foodrescueteam_domain_rules_FetchedMeal thiz, const char* id, const char* name, const char* imageUrl, const char* category);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_domain_rules_FetchedMeal thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_domain_rules_FetchedMeal thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_domain_rules_FetchedMeal thiz);
                } FetchedMeal;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_rules_RecipeRanking (*_instance)();
                  libkn_kref_kotlin_collections_List (*mergeAndRank)(libkn_kref_com_example_foodrescueteam_domain_rules_RecipeRanking thiz, libkn_kref_kotlin_collections_List candidates, libkn_kref_kotlin_collections_Map resultsByFoodId, libkn_KInt thresholdDays);
                  libkn_KInt (*weightOf)(libkn_kref_com_example_foodrescueteam_domain_rules_RecipeRanking thiz, libkn_kref_com_example_foodrescueteam_domain_rules_RescueCandidate candidate, libkn_KInt thresholdDays);
                } RecipeRanking;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_rules_RecipeSteps (*_instance)();
                  libkn_kref_kotlin_collections_List (*parse)(libkn_kref_com_example_foodrescueteam_domain_rules_RecipeSteps thiz, const char* instructions);
                  const char* (*stripLeadingNumber)(libkn_kref_com_example_foodrescueteam_domain_rules_RecipeSteps thiz, const char* line);
                } RecipeSteps;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_rules_DailyRescueCount (*DailyRescueCount)(libkn_KLong epochDay, libkn_KInt count);
                  libkn_KInt (*get_count)(libkn_kref_com_example_foodrescueteam_domain_rules_DailyRescueCount thiz);
                  libkn_KLong (*get_epochDay)(libkn_kref_com_example_foodrescueteam_domain_rules_DailyRescueCount thiz);
                  libkn_KLong (*component1)(libkn_kref_com_example_foodrescueteam_domain_rules_DailyRescueCount thiz);
                  libkn_KInt (*component2)(libkn_kref_com_example_foodrescueteam_domain_rules_DailyRescueCount thiz);
                  libkn_kref_com_example_foodrescueteam_domain_rules_DailyRescueCount (*copy)(libkn_kref_com_example_foodrescueteam_domain_rules_DailyRescueCount thiz, libkn_KLong epochDay, libkn_KInt count);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_domain_rules_DailyRescueCount thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_domain_rules_DailyRescueCount thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_domain_rules_DailyRescueCount thiz);
                } DailyRescueCount;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_rules_MonthlyStats (*MonthlyStats)(libkn_KInt year, libkn_KInt month, libkn_KInt rescuedCount, libkn_KInt discardedCount, libkn_kref_kotlin_Int rescueRatePercent);
                  libkn_KInt (*get_discardedCount)(libkn_kref_com_example_foodrescueteam_domain_rules_MonthlyStats thiz);
                  libkn_KInt (*get_month)(libkn_kref_com_example_foodrescueteam_domain_rules_MonthlyStats thiz);
                  libkn_kref_kotlin_Int (*get_rescueRatePercent)(libkn_kref_com_example_foodrescueteam_domain_rules_MonthlyStats thiz);
                  libkn_KInt (*get_rescuedCount)(libkn_kref_com_example_foodrescueteam_domain_rules_MonthlyStats thiz);
                  libkn_KInt (*get_year)(libkn_kref_com_example_foodrescueteam_domain_rules_MonthlyStats thiz);
                  libkn_KInt (*component1)(libkn_kref_com_example_foodrescueteam_domain_rules_MonthlyStats thiz);
                  libkn_KInt (*component2)(libkn_kref_com_example_foodrescueteam_domain_rules_MonthlyStats thiz);
                  libkn_KInt (*component3)(libkn_kref_com_example_foodrescueteam_domain_rules_MonthlyStats thiz);
                  libkn_KInt (*component4)(libkn_kref_com_example_foodrescueteam_domain_rules_MonthlyStats thiz);
                  libkn_kref_kotlin_Int (*component5)(libkn_kref_com_example_foodrescueteam_domain_rules_MonthlyStats thiz);
                  libkn_kref_com_example_foodrescueteam_domain_rules_MonthlyStats (*copy)(libkn_kref_com_example_foodrescueteam_domain_rules_MonthlyStats thiz, libkn_KInt year, libkn_KInt month, libkn_KInt rescuedCount, libkn_KInt discardedCount, libkn_kref_kotlin_Int rescueRatePercent);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_domain_rules_MonthlyStats thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_domain_rules_MonthlyStats thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_domain_rules_MonthlyStats thiz);
                } MonthlyStats;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_rules_StatsSummary (*StatsSummary)(libkn_kref_com_example_foodrescueteam_domain_rules_MonthlyStats monthly, libkn_kref_kotlin_collections_List last7Days, libkn_kref_kotlin_collections_List history, libkn_KBoolean hasAnyRecord);
                  libkn_KBoolean (*get_hasAnyRecord)(libkn_kref_com_example_foodrescueteam_domain_rules_StatsSummary thiz);
                  libkn_kref_kotlin_collections_List (*get_history)(libkn_kref_com_example_foodrescueteam_domain_rules_StatsSummary thiz);
                  libkn_kref_kotlin_collections_List (*get_last7Days)(libkn_kref_com_example_foodrescueteam_domain_rules_StatsSummary thiz);
                  libkn_kref_com_example_foodrescueteam_domain_rules_MonthlyStats (*get_monthly)(libkn_kref_com_example_foodrescueteam_domain_rules_StatsSummary thiz);
                  libkn_kref_com_example_foodrescueteam_domain_rules_MonthlyStats (*component1)(libkn_kref_com_example_foodrescueteam_domain_rules_StatsSummary thiz);
                  libkn_kref_kotlin_collections_List (*component2)(libkn_kref_com_example_foodrescueteam_domain_rules_StatsSummary thiz);
                  libkn_kref_kotlin_collections_List (*component3)(libkn_kref_com_example_foodrescueteam_domain_rules_StatsSummary thiz);
                  libkn_KBoolean (*component4)(libkn_kref_com_example_foodrescueteam_domain_rules_StatsSummary thiz);
                  libkn_kref_com_example_foodrescueteam_domain_rules_StatsSummary (*copy)(libkn_kref_com_example_foodrescueteam_domain_rules_StatsSummary thiz, libkn_kref_com_example_foodrescueteam_domain_rules_MonthlyStats monthly, libkn_kref_kotlin_collections_List last7Days, libkn_kref_kotlin_collections_List history, libkn_KBoolean hasAnyRecord);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_domain_rules_StatsSummary thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_domain_rules_StatsSummary thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_domain_rules_StatsSummary thiz);
                } StatsSummary;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_rules_StatsRules (*_instance)();
                  libkn_KLong (*localEpochDayOf)(libkn_kref_com_example_foodrescueteam_domain_rules_StatsRules thiz, libkn_KLong epochMillis, libkn_kref_kotlin_Function1 localParts);
                  libkn_kref_com_example_foodrescueteam_domain_rules_StatsSummary (*summarize)(libkn_kref_com_example_foodrescueteam_domain_rules_StatsRules thiz, libkn_kref_kotlin_collections_List records, libkn_KLong todayEpochDay, libkn_kref_kotlin_Function1 toLocalEpochDay);
                } StatsRules;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_rules_LocalDayParts (*LocalDayParts)(libkn_KInt year, libkn_KInt month, libkn_KInt day, libkn_KInt hour, libkn_KInt minute);
                  libkn_KInt (*get_day)(libkn_kref_com_example_foodrescueteam_domain_rules_LocalDayParts thiz);
                  libkn_KInt (*get_hour)(libkn_kref_com_example_foodrescueteam_domain_rules_LocalDayParts thiz);
                  libkn_KInt (*get_minute)(libkn_kref_com_example_foodrescueteam_domain_rules_LocalDayParts thiz);
                  libkn_KInt (*get_month)(libkn_kref_com_example_foodrescueteam_domain_rules_LocalDayParts thiz);
                  libkn_KInt (*get_year)(libkn_kref_com_example_foodrescueteam_domain_rules_LocalDayParts thiz);
                  libkn_KInt (*component1)(libkn_kref_com_example_foodrescueteam_domain_rules_LocalDayParts thiz);
                  libkn_KInt (*component2)(libkn_kref_com_example_foodrescueteam_domain_rules_LocalDayParts thiz);
                  libkn_KInt (*component3)(libkn_kref_com_example_foodrescueteam_domain_rules_LocalDayParts thiz);
                  libkn_KInt (*component4)(libkn_kref_com_example_foodrescueteam_domain_rules_LocalDayParts thiz);
                  libkn_KInt (*component5)(libkn_kref_com_example_foodrescueteam_domain_rules_LocalDayParts thiz);
                  libkn_kref_com_example_foodrescueteam_domain_rules_LocalDayParts (*copy)(libkn_kref_com_example_foodrescueteam_domain_rules_LocalDayParts thiz, libkn_KInt year, libkn_KInt month, libkn_KInt day, libkn_KInt hour, libkn_KInt minute);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_domain_rules_LocalDayParts thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_domain_rules_LocalDayParts thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_domain_rules_LocalDayParts thiz);
                } LocalDayParts;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_domain_rules_Validation (*_instance)();
                  libkn_KInt (*get_BARCODE_MAX_LENGTH)(libkn_kref_com_example_foodrescueteam_domain_rules_Validation thiz);
                  libkn_KInt (*get_BARCODE_MIN_LENGTH)(libkn_kref_com_example_foodrescueteam_domain_rules_Validation thiz);
                  libkn_KInt (*get_MAX_RESCUE_SELECTION)(libkn_kref_com_example_foodrescueteam_domain_rules_Validation thiz);
                  libkn_KInt (*get_MIN_RESCUE_SELECTION)(libkn_kref_com_example_foodrescueteam_domain_rules_Validation thiz);
                  libkn_KInt (*get_NAME_MAX_LENGTH)(libkn_kref_com_example_foodrescueteam_domain_rules_Validation thiz);
                  libkn_KDouble (*get_QUANTITY_MAX)(libkn_kref_com_example_foodrescueteam_domain_rules_Validation thiz);
                  libkn_KInt (*get_SHELF_LIFE_MAX_DAYS)(libkn_kref_com_example_foodrescueteam_domain_rules_Validation thiz);
                  const char* (*validateBarcode)(libkn_kref_com_example_foodrescueteam_domain_rules_Validation thiz, const char* raw);
                  const char* (*validateExpiry)(libkn_kref_com_example_foodrescueteam_domain_rules_Validation thiz, libkn_kref_kotlin_Long epochDay);
                  const char* (*validateName)(libkn_kref_com_example_foodrescueteam_domain_rules_Validation thiz, const char* raw);
                  const char* (*validateQuantity)(libkn_kref_com_example_foodrescueteam_domain_rules_Validation thiz, const char* raw);
                  const char* (*validateSelectionCount)(libkn_kref_com_example_foodrescueteam_domain_rules_Validation thiz, libkn_KInt count);
                  const char* (*validateShelfLife)(libkn_kref_com_example_foodrescueteam_domain_rules_Validation thiz, const char* raw);
                  const char* (*validateThreshold)(libkn_kref_com_example_foodrescueteam_domain_rules_Validation thiz, libkn_KInt days);
                } Validation;
              } rules;
            } domain;
            struct {
              struct {
                libkn_KType* (*_type)(void);
              } LocalStore;
              struct {
                libkn_KType* (*_type)(void);
                libkn_kref_com_example_foodrescueteam_platform_HttpResult (*HttpResult)(libkn_KInt status, libkn_kref_kotlin_ByteArray body);
                libkn_kref_kotlin_ByteArray (*get_body)(libkn_kref_com_example_foodrescueteam_platform_HttpResult thiz);
                libkn_KInt (*get_status)(libkn_kref_com_example_foodrescueteam_platform_HttpResult thiz);
                const char* (*bodyText)(libkn_kref_com_example_foodrescueteam_platform_HttpResult thiz);
                libkn_KInt (*component1)(libkn_kref_com_example_foodrescueteam_platform_HttpResult thiz);
                libkn_kref_kotlin_ByteArray (*component2)(libkn_kref_com_example_foodrescueteam_platform_HttpResult thiz);
                libkn_kref_com_example_foodrescueteam_platform_HttpResult (*copy)(libkn_kref_com_example_foodrescueteam_platform_HttpResult thiz, libkn_KInt status, libkn_kref_kotlin_ByteArray body);
                libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_platform_HttpResult thiz, libkn_kref_kotlin_Any other);
                libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_platform_HttpResult thiz);
                const char* (*toString)(libkn_kref_com_example_foodrescueteam_platform_HttpResult thiz);
              } HttpResult;
              struct {
                libkn_KType* (*_type)(void);
              } HttpEngine;
              struct {
                libkn_KType* (*_type)(void);
                libkn_kref_com_example_foodrescueteam_domain_rules_LocalDayParts (*localParts)(libkn_kref_com_example_foodrescueteam_platform_DateProvider thiz, libkn_KLong epochMillis);
                libkn_KLong (*nowMillis)(libkn_kref_com_example_foodrescueteam_platform_DateProvider thiz);
                libkn_KLong (*todayEpochDay)(libkn_kref_com_example_foodrescueteam_platform_DateProvider thiz);
              } DateProvider;
              struct {
                libkn_KType* (*_type)(void);
                const char* (*nextId)(libkn_kref_com_example_foodrescueteam_platform_IdGenerator thiz);
              } IdGenerator;
              struct {
                libkn_KType* (*_type)(void);
                libkn_kref_com_example_foodrescueteam_platform_StorageException (*StorageException)(const char* message);
              } StorageException;
              struct {
                libkn_KType* (*_type)(void);
                libkn_kref_com_example_foodrescueteam_platform_NetworkException (*NetworkException)(const char* message, libkn_kref_kotlin_Throwable cause);
              } NetworkException;
              struct {
                libkn_KType* (*_type)(void);
                libkn_kref_com_example_foodrescueteam_platform_BaseDateProvider (*BaseDateProvider)();
                libkn_kref_com_example_foodrescueteam_domain_rules_LocalDayParts (*localParts)(libkn_kref_com_example_foodrescueteam_platform_BaseDateProvider thiz, libkn_KLong epochMillis);
                libkn_KLong (*todayEpochDay)(libkn_kref_com_example_foodrescueteam_platform_BaseDateProvider thiz);
              } BaseDateProvider;
              struct {
                libkn_KType* (*_type)(void);
                libkn_kref_com_example_foodrescueteam_platform_PlatformDependencies (*PlatformDependencies)(libkn_kref_com_example_foodrescueteam_platform_LocalStore localStore, libkn_kref_com_example_foodrescueteam_platform_HttpEngine httpEngine, libkn_kref_com_example_foodrescueteam_platform_DateProvider dateProvider, libkn_kref_com_example_foodrescueteam_platform_IdGenerator idGenerator);
                libkn_kref_com_example_foodrescueteam_platform_DateProvider (*get_dateProvider)(libkn_kref_com_example_foodrescueteam_platform_PlatformDependencies thiz);
                libkn_kref_com_example_foodrescueteam_platform_HttpEngine (*get_httpEngine)(libkn_kref_com_example_foodrescueteam_platform_PlatformDependencies thiz);
                libkn_kref_com_example_foodrescueteam_platform_IdGenerator (*get_idGenerator)(libkn_kref_com_example_foodrescueteam_platform_PlatformDependencies thiz);
                libkn_kref_com_example_foodrescueteam_platform_LocalStore (*get_localStore)(libkn_kref_com_example_foodrescueteam_platform_PlatformDependencies thiz);
              } PlatformDependencies;
              libkn_kref_com_example_foodrescueteam_platform_PlatformDependencies (*createPlatformDependencies)();
            } platform;
            struct {
              struct {
                libkn_KType* (*_type)(void);
                libkn_kref_com_example_foodrescueteam_presentation_AppStore (*AppStore)(libkn_kref_com_example_foodrescueteam_platform_PlatformDependencies deps);
                libkn_kref_kotlinx_coroutines_flow_StateFlow (*get_coreState)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                libkn_kref_kotlinx_coroutines_flow_StateFlow (*get_detail)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                libkn_kref_kotlinx_coroutines_flow_StateFlow (*get_editor)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                libkn_kref_kotlinx_coroutines_flow_StateFlow (*get_fridge)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                libkn_kref_com_example_foodrescueteam_util_ImageLoader (*get_imageLoader)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                libkn_kref_kotlinx_coroutines_flow_SharedFlow (*get_messages)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                libkn_kref_kotlinx_coroutines_flow_StateFlow (*get_rescue)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                libkn_kref_kotlinx_coroutines_flow_StateFlow (*get_settings)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                libkn_kref_kotlinx_coroutines_flow_StateFlow (*get_stats)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                libkn_kref_kotlinx_coroutines_flow_StateFlow (*get_subRoute)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                libkn_kref_kotlinx_coroutines_flow_StateFlow (*get_tab)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                void (*adoptSuggestion)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                void (*applyPickedExpiryDate)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz, libkn_KLong epochDay);
                void (*applyQuickExpiryDays)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz, libkn_KInt days);
                void (*applyQuickFoodName)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz, const char* name);
                void (*clearEditorBarcode)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                void (*confirmClearCache)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                void (*confirmCompleteRescue)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                void (*confirmFoodAction)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                void (*confirmRestoreDemo)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                void (*dismissCompleteDialog)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                void (*dismissFoodConfirm)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                void (*dismissSettingsConfirm)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                void (*generateRescuePlan)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                void (*importDemoFoods)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                void (*initialize)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                void (*navigateBack)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                void (*onTabSelected)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz, libkn_kref_com_example_foodrescueteam_presentation_BottomTab target);
                void (*openAddFood)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                void (*openCompleteDialog)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                void (*openEditFood)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz, const char* foodId);
                void (*openRecipeDetail)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz, libkn_kref_com_example_foodrescueteam_domain_model_RecipeSummary recipe);
                void (*openSettings)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                void (*queryBarcode)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                void (*requestClearCache)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                void (*requestDiscard)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz, libkn_kref_com_example_foodrescueteam_domain_model_FoodItem food);
                void (*requestEat)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz, libkn_kref_com_example_foodrescueteam_domain_model_FoodItem food);
                void (*requestRestoreDemo)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                void (*retryLoadCore)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                void (*retryRecipeDetail)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                void (*retryRescuePlan)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                void (*saveEditor)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                void (*selectFridgeFilter)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz, libkn_kref_com_example_foodrescueteam_domain_model_StorageLocation location);
                void (*selectThreshold)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz, libkn_KInt days);
                void (*setEditorInputMode)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz, libkn_kref_com_example_foodrescueteam_presentation_EditorInputMode mode);
                void (*toggleConsumable)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz, const char* foodId);
                void (*toggleRescueSelection)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz, const char* foodId);
                void (*toggleTranslation)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz);
                void (*updateEditorBarcode)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz, const char* value);
                void (*updateEditorLocation)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz, libkn_kref_com_example_foodrescueteam_domain_model_StorageLocation location);
                void (*updateEditorName)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz, const char* value);
                void (*updateEditorQuantity)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz, const char* value);
                void (*updateEditorShelfLife)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz, const char* value);
                void (*updateEditorUnit)(libkn_kref_com_example_foodrescueteam_presentation_AppStore thiz, const char* value);
              } AppStore;
              struct {
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_presentation_CoreUiState_Loading (*_instance)();
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_presentation_CoreUiState_Loading thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_presentation_CoreUiState_Loading thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_presentation_CoreUiState_Loading thiz);
                } Loading;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_presentation_CoreUiState_Ready (*_instance)();
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_presentation_CoreUiState_Ready thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_presentation_CoreUiState_Ready thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_presentation_CoreUiState_Ready thiz);
                } Ready;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_presentation_CoreUiState_RecoverableError (*RecoverableError)(const char* message);
                  const char* (*get_message)(libkn_kref_com_example_foodrescueteam_presentation_CoreUiState_RecoverableError thiz);
                  const char* (*component1)(libkn_kref_com_example_foodrescueteam_presentation_CoreUiState_RecoverableError thiz);
                  libkn_kref_com_example_foodrescueteam_presentation_CoreUiState_RecoverableError (*copy)(libkn_kref_com_example_foodrescueteam_presentation_CoreUiState_RecoverableError thiz, const char* message);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_presentation_CoreUiState_RecoverableError thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_presentation_CoreUiState_RecoverableError thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_presentation_CoreUiState_RecoverableError thiz);
                } RecoverableError;
                libkn_KType* (*_type)(void);
              } CoreUiState;
              struct {
                struct {
                  libkn_kref_com_example_foodrescueteam_presentation_BottomTab (*get)(); /* enum entry for FRIDGE. */
                } FRIDGE;
                struct {
                  libkn_kref_com_example_foodrescueteam_presentation_BottomTab (*get)(); /* enum entry for RESCUE. */
                } RESCUE;
                struct {
                  libkn_kref_com_example_foodrescueteam_presentation_BottomTab (*get)(); /* enum entry for STATS. */
                } STATS;
                libkn_KType* (*_type)(void);
                const char* (*get_emoji)(libkn_kref_com_example_foodrescueteam_presentation_BottomTab thiz);
                const char* (*get_label)(libkn_kref_com_example_foodrescueteam_presentation_BottomTab thiz);
              } BottomTab;
              struct {
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_presentation_SubRoute_FoodEditor (*FoodEditor)(const char* editingFoodId);
                  const char* (*get_editingFoodId)(libkn_kref_com_example_foodrescueteam_presentation_SubRoute_FoodEditor thiz);
                  const char* (*component1)(libkn_kref_com_example_foodrescueteam_presentation_SubRoute_FoodEditor thiz);
                  libkn_kref_com_example_foodrescueteam_presentation_SubRoute_FoodEditor (*copy)(libkn_kref_com_example_foodrescueteam_presentation_SubRoute_FoodEditor thiz, const char* editingFoodId);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_presentation_SubRoute_FoodEditor thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_presentation_SubRoute_FoodEditor thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_presentation_SubRoute_FoodEditor thiz);
                } FoodEditor;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_presentation_SubRoute_RecipeDetailRoute (*RecipeDetailRoute)(libkn_kref_com_example_foodrescueteam_domain_model_RecipeSummary recipe);
                  libkn_kref_com_example_foodrescueteam_domain_model_RecipeSummary (*get_recipe)(libkn_kref_com_example_foodrescueteam_presentation_SubRoute_RecipeDetailRoute thiz);
                  libkn_kref_com_example_foodrescueteam_domain_model_RecipeSummary (*component1)(libkn_kref_com_example_foodrescueteam_presentation_SubRoute_RecipeDetailRoute thiz);
                  libkn_kref_com_example_foodrescueteam_presentation_SubRoute_RecipeDetailRoute (*copy)(libkn_kref_com_example_foodrescueteam_presentation_SubRoute_RecipeDetailRoute thiz, libkn_kref_com_example_foodrescueteam_domain_model_RecipeSummary recipe);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_presentation_SubRoute_RecipeDetailRoute thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_presentation_SubRoute_RecipeDetailRoute thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_presentation_SubRoute_RecipeDetailRoute thiz);
                } RecipeDetailRoute;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_presentation_SubRoute_Settings (*_instance)();
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_presentation_SubRoute_Settings thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_presentation_SubRoute_Settings thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_presentation_SubRoute_Settings thiz);
                } Settings;
                libkn_KType* (*_type)(void);
              } SubRoute;
              struct {
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_presentation_FoodConfirmAction_Eat (*Eat)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem food);
                  libkn_kref_com_example_foodrescueteam_domain_model_FoodItem (*get_food)(libkn_kref_com_example_foodrescueteam_presentation_FoodConfirmAction_Eat thiz);
                  libkn_kref_com_example_foodrescueteam_domain_model_FoodItem (*component1)(libkn_kref_com_example_foodrescueteam_presentation_FoodConfirmAction_Eat thiz);
                  libkn_kref_com_example_foodrescueteam_presentation_FoodConfirmAction_Eat (*copy)(libkn_kref_com_example_foodrescueteam_presentation_FoodConfirmAction_Eat thiz, libkn_kref_com_example_foodrescueteam_domain_model_FoodItem food);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_presentation_FoodConfirmAction_Eat thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_presentation_FoodConfirmAction_Eat thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_presentation_FoodConfirmAction_Eat thiz);
                } Eat;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_presentation_FoodConfirmAction_Discard (*Discard)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem food);
                  libkn_kref_com_example_foodrescueteam_domain_model_FoodItem (*get_food)(libkn_kref_com_example_foodrescueteam_presentation_FoodConfirmAction_Discard thiz);
                  libkn_kref_com_example_foodrescueteam_domain_model_FoodItem (*component1)(libkn_kref_com_example_foodrescueteam_presentation_FoodConfirmAction_Discard thiz);
                  libkn_kref_com_example_foodrescueteam_presentation_FoodConfirmAction_Discard (*copy)(libkn_kref_com_example_foodrescueteam_presentation_FoodConfirmAction_Discard thiz, libkn_kref_com_example_foodrescueteam_domain_model_FoodItem food);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_presentation_FoodConfirmAction_Discard thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_presentation_FoodConfirmAction_Discard thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_presentation_FoodConfirmAction_Discard thiz);
                } Discard;
                libkn_KType* (*_type)(void);
                libkn_kref_com_example_foodrescueteam_domain_model_FoodItem (*get_food)(libkn_kref_com_example_foodrescueteam_presentation_FoodConfirmAction thiz);
              } FoodConfirmAction;
              struct {
                libkn_KType* (*_type)(void);
                libkn_kref_com_example_foodrescueteam_presentation_FoodCardModel (*FoodCardModel)(libkn_kref_com_example_foodrescueteam_domain_model_FoodItem food, libkn_KLong daysLeft, libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryGroup group, const char* countdown, libkn_KBoolean canEat);
                libkn_KBoolean (*get_canEat)(libkn_kref_com_example_foodrescueteam_presentation_FoodCardModel thiz);
                const char* (*get_countdown)(libkn_kref_com_example_foodrescueteam_presentation_FoodCardModel thiz);
                libkn_KLong (*get_daysLeft)(libkn_kref_com_example_foodrescueteam_presentation_FoodCardModel thiz);
                libkn_kref_com_example_foodrescueteam_domain_model_FoodItem (*get_food)(libkn_kref_com_example_foodrescueteam_presentation_FoodCardModel thiz);
                libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryGroup (*get_group)(libkn_kref_com_example_foodrescueteam_presentation_FoodCardModel thiz);
                libkn_kref_com_example_foodrescueteam_domain_model_FoodItem (*component1)(libkn_kref_com_example_foodrescueteam_presentation_FoodCardModel thiz);
                libkn_KLong (*component2)(libkn_kref_com_example_foodrescueteam_presentation_FoodCardModel thiz);
                libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryGroup (*component3)(libkn_kref_com_example_foodrescueteam_presentation_FoodCardModel thiz);
                const char* (*component4)(libkn_kref_com_example_foodrescueteam_presentation_FoodCardModel thiz);
                libkn_KBoolean (*component5)(libkn_kref_com_example_foodrescueteam_presentation_FoodCardModel thiz);
                libkn_kref_com_example_foodrescueteam_presentation_FoodCardModel (*copy)(libkn_kref_com_example_foodrescueteam_presentation_FoodCardModel thiz, libkn_kref_com_example_foodrescueteam_domain_model_FoodItem food, libkn_KLong daysLeft, libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryGroup group, const char* countdown, libkn_KBoolean canEat);
                libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_presentation_FoodCardModel thiz, libkn_kref_kotlin_Any other);
                libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_presentation_FoodCardModel thiz);
                const char* (*toString)(libkn_kref_com_example_foodrescueteam_presentation_FoodCardModel thiz);
              } FoodCardModel;
              struct {
                libkn_KType* (*_type)(void);
                libkn_kref_com_example_foodrescueteam_presentation_FridgeGroupModel (*FridgeGroupModel)(libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryGroup group, libkn_kref_kotlin_collections_List items);
                libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryGroup (*get_group)(libkn_kref_com_example_foodrescueteam_presentation_FridgeGroupModel thiz);
                libkn_kref_kotlin_collections_List (*get_items)(libkn_kref_com_example_foodrescueteam_presentation_FridgeGroupModel thiz);
                libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryGroup (*component1)(libkn_kref_com_example_foodrescueteam_presentation_FridgeGroupModel thiz);
                libkn_kref_kotlin_collections_List (*component2)(libkn_kref_com_example_foodrescueteam_presentation_FridgeGroupModel thiz);
                libkn_kref_com_example_foodrescueteam_presentation_FridgeGroupModel (*copy)(libkn_kref_com_example_foodrescueteam_presentation_FridgeGroupModel thiz, libkn_kref_com_example_foodrescueteam_domain_rules_ExpiryGroup group, libkn_kref_kotlin_collections_List items);
                libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_presentation_FridgeGroupModel thiz, libkn_kref_kotlin_Any other);
                libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_presentation_FridgeGroupModel thiz);
                const char* (*toString)(libkn_kref_com_example_foodrescueteam_presentation_FridgeGroupModel thiz);
              } FridgeGroupModel;
              struct {
                libkn_KType* (*_type)(void);
                libkn_kref_com_example_foodrescueteam_presentation_FridgeUiState (*FridgeUiState)(libkn_KInt todayRescueCount, libkn_KInt expiredCount, libkn_KInt inStockTotal, libkn_kref_com_example_foodrescueteam_domain_model_StorageLocation filter, libkn_kref_kotlin_collections_List groups, libkn_KBoolean isEmptyInventory, libkn_KBoolean isFilterEmpty, libkn_kref_com_example_foodrescueteam_presentation_FoodConfirmAction confirm, libkn_KBoolean processing);
                libkn_kref_com_example_foodrescueteam_presentation_FoodConfirmAction (*get_confirm)(libkn_kref_com_example_foodrescueteam_presentation_FridgeUiState thiz);
                libkn_KInt (*get_expiredCount)(libkn_kref_com_example_foodrescueteam_presentation_FridgeUiState thiz);
                libkn_kref_com_example_foodrescueteam_domain_model_StorageLocation (*get_filter)(libkn_kref_com_example_foodrescueteam_presentation_FridgeUiState thiz);
                libkn_kref_kotlin_collections_List (*get_groups)(libkn_kref_com_example_foodrescueteam_presentation_FridgeUiState thiz);
                libkn_KInt (*get_inStockTotal)(libkn_kref_com_example_foodrescueteam_presentation_FridgeUiState thiz);
                libkn_KBoolean (*get_isEmptyInventory)(libkn_kref_com_example_foodrescueteam_presentation_FridgeUiState thiz);
                libkn_KBoolean (*get_isFilterEmpty)(libkn_kref_com_example_foodrescueteam_presentation_FridgeUiState thiz);
                libkn_KBoolean (*get_processing)(libkn_kref_com_example_foodrescueteam_presentation_FridgeUiState thiz);
                libkn_KInt (*get_todayRescueCount)(libkn_kref_com_example_foodrescueteam_presentation_FridgeUiState thiz);
                libkn_KInt (*component1)(libkn_kref_com_example_foodrescueteam_presentation_FridgeUiState thiz);
                libkn_KInt (*component2)(libkn_kref_com_example_foodrescueteam_presentation_FridgeUiState thiz);
                libkn_KInt (*component3)(libkn_kref_com_example_foodrescueteam_presentation_FridgeUiState thiz);
                libkn_kref_com_example_foodrescueteam_domain_model_StorageLocation (*component4)(libkn_kref_com_example_foodrescueteam_presentation_FridgeUiState thiz);
                libkn_kref_kotlin_collections_List (*component5)(libkn_kref_com_example_foodrescueteam_presentation_FridgeUiState thiz);
                libkn_KBoolean (*component6)(libkn_kref_com_example_foodrescueteam_presentation_FridgeUiState thiz);
                libkn_KBoolean (*component7)(libkn_kref_com_example_foodrescueteam_presentation_FridgeUiState thiz);
                libkn_kref_com_example_foodrescueteam_presentation_FoodConfirmAction (*component8)(libkn_kref_com_example_foodrescueteam_presentation_FridgeUiState thiz);
                libkn_KBoolean (*component9)(libkn_kref_com_example_foodrescueteam_presentation_FridgeUiState thiz);
                libkn_kref_com_example_foodrescueteam_presentation_FridgeUiState (*copy)(libkn_kref_com_example_foodrescueteam_presentation_FridgeUiState thiz, libkn_KInt todayRescueCount, libkn_KInt expiredCount, libkn_KInt inStockTotal, libkn_kref_com_example_foodrescueteam_domain_model_StorageLocation filter, libkn_kref_kotlin_collections_List groups, libkn_KBoolean isEmptyInventory, libkn_KBoolean isFilterEmpty, libkn_kref_com_example_foodrescueteam_presentation_FoodConfirmAction confirm, libkn_KBoolean processing);
                libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_presentation_FridgeUiState thiz, libkn_kref_kotlin_Any other);
                libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_presentation_FridgeUiState thiz);
                const char* (*toString)(libkn_kref_com_example_foodrescueteam_presentation_FridgeUiState thiz);
              } FridgeUiState;
              struct {
                struct {
                  libkn_kref_com_example_foodrescueteam_presentation_EditorMode (*get)(); /* enum entry for ADD. */
                } ADD;
                struct {
                  libkn_kref_com_example_foodrescueteam_presentation_EditorMode (*get)(); /* enum entry for EDIT. */
                } EDIT;
                libkn_KType* (*_type)(void);
              } EditorMode;
              struct {
                struct {
                  libkn_kref_com_example_foodrescueteam_presentation_EditorInputMode (*get)(); /* enum entry for MANUAL. */
                } MANUAL;
                struct {
                  libkn_kref_com_example_foodrescueteam_presentation_EditorInputMode (*get)(); /* enum entry for BARCODE. */
                } BARCODE;
                libkn_KType* (*_type)(void);
              } EditorInputMode;
              struct {
                struct {
                  libkn_kref_com_example_foodrescueteam_presentation_EditorField (*get)(); /* enum entry for NAME. */
                } NAME;
                struct {
                  libkn_kref_com_example_foodrescueteam_presentation_EditorField (*get)(); /* enum entry for QUANTITY. */
                } QUANTITY;
                struct {
                  libkn_kref_com_example_foodrescueteam_presentation_EditorField (*get)(); /* enum entry for EXPIRY. */
                } EXPIRY;
                struct {
                  libkn_kref_com_example_foodrescueteam_presentation_EditorField (*get)(); /* enum entry for BARCODE. */
                } BARCODE;
                struct {
                  libkn_kref_com_example_foodrescueteam_presentation_EditorField (*get)(); /* enum entry for SHELF_LIFE. */
                } SHELF_LIFE;
                libkn_KType* (*_type)(void);
              } EditorField;
              struct {
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_Idle (*_instance)();
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_Idle thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_Idle thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_Idle thiz);
                } Idle;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_Loading (*_instance)();
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_Loading thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_Loading thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_Loading thiz);
                } Loading;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_Success (*Success)(const char* name);
                  const char* (*get_name)(libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_Success thiz);
                  const char* (*component1)(libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_Success thiz);
                  libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_Success (*copy)(libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_Success thiz, const char* name);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_Success thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_Success thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_Success thiz);
                } Success;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_NotFound (*_instance)();
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_NotFound thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_NotFound thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_NotFound thiz);
                } NotFound;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_Failed (*Failed)(const char* reason);
                  const char* (*get_reason)(libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_Failed thiz);
                  const char* (*component1)(libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_Failed thiz);
                  libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_Failed (*copy)(libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_Failed thiz, const char* reason);
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_Failed thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_Failed thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState_Failed thiz);
                } Failed;
                libkn_KType* (*_type)(void);
              } BarcodeQueryState;
              struct {
                libkn_KType* (*_type)(void);
                libkn_kref_com_example_foodrescueteam_presentation_EditorUiState (*EditorUiState)(libkn_kref_com_example_foodrescueteam_presentation_EditorMode mode, const char* editingFoodId, libkn_kref_com_example_foodrescueteam_presentation_EditorInputMode inputMode, const char* name, const char* quantityText, const char* unit, libkn_kref_com_example_foodrescueteam_domain_model_StorageLocation location, libkn_kref_kotlin_Long expiryEpochDay, libkn_KBoolean expiryEstimated, const char* barcode, const char* brand, const char* specification, const char* productCategory, const char* imageUrl, const char* shelfLifeText, libkn_kref_com_example_foodrescueteam_domain_model_FoodSource source, libkn_kref_kotlin_collections_Map errors, libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState barcodeState, libkn_kref_com_example_foodrescueteam_domain_model_ProductSuggestion suggestion, libkn_KBoolean saving, const char* saveError);
                const char* (*get_barcode)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState (*get_barcodeState)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                const char* (*get_brand)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                const char* (*get_editingFoodId)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                libkn_kref_kotlin_collections_Map (*get_errors)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                libkn_kref_kotlin_Long (*get_expiryEpochDay)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                libkn_KBoolean (*get_expiryEstimated)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                const char* (*get_imageUrl)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                libkn_kref_com_example_foodrescueteam_presentation_EditorInputMode (*get_inputMode)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                libkn_kref_com_example_foodrescueteam_domain_model_StorageLocation (*get_location)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                libkn_kref_com_example_foodrescueteam_presentation_EditorMode (*get_mode)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                const char* (*get_name)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                const char* (*get_productCategory)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                const char* (*get_quantityText)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                const char* (*get_saveError)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                libkn_KBoolean (*get_saving)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                const char* (*get_shelfLifeText)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                libkn_kref_com_example_foodrescueteam_domain_model_FoodSource (*get_source)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                const char* (*get_specification)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                libkn_kref_com_example_foodrescueteam_domain_model_ProductSuggestion (*get_suggestion)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                const char* (*get_unit)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                libkn_kref_com_example_foodrescueteam_presentation_EditorMode (*component1)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                const char* (*component10)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                const char* (*component11)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                const char* (*component12)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                const char* (*component13)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                const char* (*component14)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                const char* (*component15)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                libkn_kref_com_example_foodrescueteam_domain_model_FoodSource (*component16)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                libkn_kref_kotlin_collections_Map (*component17)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState (*component18)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                libkn_kref_com_example_foodrescueteam_domain_model_ProductSuggestion (*component19)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                const char* (*component2)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                libkn_KBoolean (*component20)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                const char* (*component21)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                libkn_kref_com_example_foodrescueteam_presentation_EditorInputMode (*component3)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                const char* (*component4)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                const char* (*component5)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                const char* (*component6)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                libkn_kref_com_example_foodrescueteam_domain_model_StorageLocation (*component7)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                libkn_kref_kotlin_Long (*component8)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                libkn_KBoolean (*component9)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                libkn_kref_com_example_foodrescueteam_presentation_EditorUiState (*copy)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz, libkn_kref_com_example_foodrescueteam_presentation_EditorMode mode, const char* editingFoodId, libkn_kref_com_example_foodrescueteam_presentation_EditorInputMode inputMode, const char* name, const char* quantityText, const char* unit, libkn_kref_com_example_foodrescueteam_domain_model_StorageLocation location, libkn_kref_kotlin_Long expiryEpochDay, libkn_KBoolean expiryEstimated, const char* barcode, const char* brand, const char* specification, const char* productCategory, const char* imageUrl, const char* shelfLifeText, libkn_kref_com_example_foodrescueteam_domain_model_FoodSource source, libkn_kref_kotlin_collections_Map errors, libkn_kref_com_example_foodrescueteam_presentation_BarcodeQueryState barcodeState, libkn_kref_com_example_foodrescueteam_domain_model_ProductSuggestion suggestion, libkn_KBoolean saving, const char* saveError);
                libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz, libkn_kref_kotlin_Any other);
                libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
                const char* (*toString)(libkn_kref_com_example_foodrescueteam_presentation_EditorUiState thiz);
              } EditorUiState;
              struct {
                libkn_KType* (*_type)(void);
                libkn_kref_com_example_foodrescueteam_presentation_RescueCandidateModel (*RescueCandidateModel)(libkn_kref_com_example_foodrescueteam_domain_rules_RescueCandidate candidate, libkn_KBoolean selected, libkn_kref_com_example_foodrescueteam_domain_model_QueryStatus status);
                libkn_kref_com_example_foodrescueteam_domain_rules_RescueCandidate (*get_candidate)(libkn_kref_com_example_foodrescueteam_presentation_RescueCandidateModel thiz);
                libkn_KBoolean (*get_selected)(libkn_kref_com_example_foodrescueteam_presentation_RescueCandidateModel thiz);
                libkn_kref_com_example_foodrescueteam_domain_model_QueryStatus (*get_status)(libkn_kref_com_example_foodrescueteam_presentation_RescueCandidateModel thiz);
                libkn_kref_com_example_foodrescueteam_domain_rules_RescueCandidate (*component1)(libkn_kref_com_example_foodrescueteam_presentation_RescueCandidateModel thiz);
                libkn_KBoolean (*component2)(libkn_kref_com_example_foodrescueteam_presentation_RescueCandidateModel thiz);
                libkn_kref_com_example_foodrescueteam_domain_model_QueryStatus (*component3)(libkn_kref_com_example_foodrescueteam_presentation_RescueCandidateModel thiz);
                libkn_kref_com_example_foodrescueteam_presentation_RescueCandidateModel (*copy)(libkn_kref_com_example_foodrescueteam_presentation_RescueCandidateModel thiz, libkn_kref_com_example_foodrescueteam_domain_rules_RescueCandidate candidate, libkn_KBoolean selected, libkn_kref_com_example_foodrescueteam_domain_model_QueryStatus status);
                libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_presentation_RescueCandidateModel thiz, libkn_kref_kotlin_Any other);
                libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_presentation_RescueCandidateModel thiz);
                const char* (*toString)(libkn_kref_com_example_foodrescueteam_presentation_RescueCandidateModel thiz);
              } RescueCandidateModel;
              struct {
                struct {
                  libkn_kref_com_example_foodrescueteam_presentation_PlanStatus (*get)(); /* enum entry for IDLE. */
                } IDLE;
                struct {
                  libkn_kref_com_example_foodrescueteam_presentation_PlanStatus (*get)(); /* enum entry for LOADING. */
                } LOADING;
                struct {
                  libkn_kref_com_example_foodrescueteam_presentation_PlanStatus (*get)(); /* enum entry for SUCCESS. */
                } SUCCESS;
                struct {
                  libkn_kref_com_example_foodrescueteam_presentation_PlanStatus (*get)(); /* enum entry for PARTIAL_SUCCESS. */
                } PARTIAL_SUCCESS;
                struct {
                  libkn_kref_com_example_foodrescueteam_presentation_PlanStatus (*get)(); /* enum entry for OFFLINE_CACHE. */
                } OFFLINE_CACHE;
                struct {
                  libkn_kref_com_example_foodrescueteam_presentation_PlanStatus (*get)(); /* enum entry for FAILED. */
                } FAILED;
                libkn_KType* (*_type)(void);
              } PlanStatus;
              struct {
                libkn_KType* (*_type)(void);
                libkn_kref_com_example_foodrescueteam_presentation_RescueUiState (*RescueUiState)(libkn_KInt thresholdDays, libkn_kref_kotlin_collections_List candidates, libkn_KInt allInStockCount, libkn_kref_kotlin_collections_List unmappedNames, libkn_KInt expiredCount, libkn_KInt selectedCount, libkn_kref_com_example_foodrescueteam_presentation_PlanStatus planStatus, libkn_kref_kotlin_collections_List recipes, libkn_kref_kotlin_collections_List failedFoodIds, libkn_kref_kotlin_collections_List failedFoodNames, libkn_kref_kotlin_Long cachedAt, libkn_kref_com_example_foodrescueteam_domain_model_RecipeCache cachedPlan, const char* errorMessage);
                libkn_KInt (*get_allInStockCount)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz);
                libkn_kref_kotlin_Long (*get_cachedAt)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz);
                libkn_kref_com_example_foodrescueteam_domain_model_RecipeCache (*get_cachedPlan)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz);
                libkn_kref_kotlin_collections_List (*get_candidates)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz);
                const char* (*get_errorMessage)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz);
                libkn_KInt (*get_expiredCount)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz);
                libkn_kref_kotlin_collections_List (*get_failedFoodIds)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz);
                libkn_kref_kotlin_collections_List (*get_failedFoodNames)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz);
                libkn_kref_com_example_foodrescueteam_presentation_PlanStatus (*get_planStatus)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz);
                libkn_kref_kotlin_collections_List (*get_recipes)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz);
                libkn_KInt (*get_selectedCount)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz);
                libkn_KInt (*get_thresholdDays)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz);
                libkn_kref_kotlin_collections_List (*get_unmappedNames)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz);
                libkn_KInt (*component1)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz);
                libkn_kref_kotlin_collections_List (*component10)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz);
                libkn_kref_kotlin_Long (*component11)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz);
                libkn_kref_com_example_foodrescueteam_domain_model_RecipeCache (*component12)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz);
                const char* (*component13)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz);
                libkn_kref_kotlin_collections_List (*component2)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz);
                libkn_KInt (*component3)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz);
                libkn_kref_kotlin_collections_List (*component4)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz);
                libkn_KInt (*component5)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz);
                libkn_KInt (*component6)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz);
                libkn_kref_com_example_foodrescueteam_presentation_PlanStatus (*component7)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz);
                libkn_kref_kotlin_collections_List (*component8)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz);
                libkn_kref_kotlin_collections_List (*component9)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz);
                libkn_kref_com_example_foodrescueteam_presentation_RescueUiState (*copy)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz, libkn_KInt thresholdDays, libkn_kref_kotlin_collections_List candidates, libkn_KInt allInStockCount, libkn_kref_kotlin_collections_List unmappedNames, libkn_KInt expiredCount, libkn_KInt selectedCount, libkn_kref_com_example_foodrescueteam_presentation_PlanStatus planStatus, libkn_kref_kotlin_collections_List recipes, libkn_kref_kotlin_collections_List failedFoodIds, libkn_kref_kotlin_collections_List failedFoodNames, libkn_kref_kotlin_Long cachedAt, libkn_kref_com_example_foodrescueteam_domain_model_RecipeCache cachedPlan, const char* errorMessage);
                libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz, libkn_kref_kotlin_Any other);
                libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz);
                const char* (*toString)(libkn_kref_com_example_foodrescueteam_presentation_RescueUiState thiz);
              } RescueUiState;
              struct {
                libkn_KType* (*_type)(void);
                libkn_kref_com_example_foodrescueteam_presentation_ConsumableFood (*ConsumableFood)(const char* foodId, const char* name, const char* countdown, libkn_KBoolean checked);
                libkn_KBoolean (*get_checked)(libkn_kref_com_example_foodrescueteam_presentation_ConsumableFood thiz);
                const char* (*get_countdown)(libkn_kref_com_example_foodrescueteam_presentation_ConsumableFood thiz);
                const char* (*get_foodId)(libkn_kref_com_example_foodrescueteam_presentation_ConsumableFood thiz);
                const char* (*get_name)(libkn_kref_com_example_foodrescueteam_presentation_ConsumableFood thiz);
                const char* (*component1)(libkn_kref_com_example_foodrescueteam_presentation_ConsumableFood thiz);
                const char* (*component2)(libkn_kref_com_example_foodrescueteam_presentation_ConsumableFood thiz);
                const char* (*component3)(libkn_kref_com_example_foodrescueteam_presentation_ConsumableFood thiz);
                libkn_KBoolean (*component4)(libkn_kref_com_example_foodrescueteam_presentation_ConsumableFood thiz);
                libkn_kref_com_example_foodrescueteam_presentation_ConsumableFood (*copy)(libkn_kref_com_example_foodrescueteam_presentation_ConsumableFood thiz, const char* foodId, const char* name, const char* countdown, libkn_KBoolean checked);
                libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_presentation_ConsumableFood thiz, libkn_kref_kotlin_Any other);
                libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_presentation_ConsumableFood thiz);
                const char* (*toString)(libkn_kref_com_example_foodrescueteam_presentation_ConsumableFood thiz);
              } ConsumableFood;
              struct {
                libkn_KType* (*_type)(void);
                libkn_kref_com_example_foodrescueteam_presentation_DetailUiState (*DetailUiState)(const char* recipeId, const char* name, const char* imageUrl, const char* category, libkn_kref_kotlin_collections_List matchedFoodNames, libkn_kref_kotlin_collections_Set matchedKeys, libkn_KBoolean loading, libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail detail, const char* error, libkn_KBoolean showCompleteDialog, libkn_kref_kotlin_collections_List consumables, const char* dialogError, libkn_KBoolean completing, libkn_kref_com_example_foodrescueteam_domain_model_RecipeTranslation translation, libkn_KBoolean showTranslation, libkn_KBoolean translating, const char* translationError);
                const char* (*get_category)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                libkn_KBoolean (*get_completing)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                libkn_kref_kotlin_collections_List (*get_consumables)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail (*get_detail)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                const char* (*get_dialogError)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                const char* (*get_error)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                const char* (*get_imageUrl)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                libkn_KBoolean (*get_loading)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                libkn_kref_kotlin_collections_List (*get_matchedFoodNames)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                libkn_kref_kotlin_collections_Set (*get_matchedKeys)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                const char* (*get_name)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                const char* (*get_recipeId)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                libkn_KBoolean (*get_showCompleteDialog)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                libkn_KBoolean (*get_showTranslation)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                libkn_KBoolean (*get_translating)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                libkn_kref_com_example_foodrescueteam_domain_model_RecipeTranslation (*get_translation)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                const char* (*get_translationError)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                const char* (*component1)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                libkn_KBoolean (*component10)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                libkn_kref_kotlin_collections_List (*component11)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                const char* (*component12)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                libkn_KBoolean (*component13)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                libkn_kref_com_example_foodrescueteam_domain_model_RecipeTranslation (*component14)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                libkn_KBoolean (*component15)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                libkn_KBoolean (*component16)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                const char* (*component17)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                const char* (*component2)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                const char* (*component3)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                const char* (*component4)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                libkn_kref_kotlin_collections_List (*component5)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                libkn_kref_kotlin_collections_Set (*component6)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                libkn_KBoolean (*component7)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail (*component8)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                const char* (*component9)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                libkn_kref_com_example_foodrescueteam_presentation_DetailUiState (*copy)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz, const char* recipeId, const char* name, const char* imageUrl, const char* category, libkn_kref_kotlin_collections_List matchedFoodNames, libkn_kref_kotlin_collections_Set matchedKeys, libkn_KBoolean loading, libkn_kref_com_example_foodrescueteam_domain_model_RecipeDetail detail, const char* error, libkn_KBoolean showCompleteDialog, libkn_kref_kotlin_collections_List consumables, const char* dialogError, libkn_KBoolean completing, libkn_kref_com_example_foodrescueteam_domain_model_RecipeTranslation translation, libkn_KBoolean showTranslation, libkn_KBoolean translating, const char* translationError);
                libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz, libkn_kref_kotlin_Any other);
                libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
                const char* (*toString)(libkn_kref_com_example_foodrescueteam_presentation_DetailUiState thiz);
              } DetailUiState;
              struct {
                libkn_KType* (*_type)(void);
                libkn_kref_com_example_foodrescueteam_presentation_DailyBarModel (*DailyBarModel)(libkn_KLong epochDay, const char* label, libkn_KInt count);
                libkn_KInt (*get_count)(libkn_kref_com_example_foodrescueteam_presentation_DailyBarModel thiz);
                libkn_KLong (*get_epochDay)(libkn_kref_com_example_foodrescueteam_presentation_DailyBarModel thiz);
                const char* (*get_label)(libkn_kref_com_example_foodrescueteam_presentation_DailyBarModel thiz);
                libkn_KLong (*component1)(libkn_kref_com_example_foodrescueteam_presentation_DailyBarModel thiz);
                const char* (*component2)(libkn_kref_com_example_foodrescueteam_presentation_DailyBarModel thiz);
                libkn_KInt (*component3)(libkn_kref_com_example_foodrescueteam_presentation_DailyBarModel thiz);
                libkn_kref_com_example_foodrescueteam_presentation_DailyBarModel (*copy)(libkn_kref_com_example_foodrescueteam_presentation_DailyBarModel thiz, libkn_KLong epochDay, const char* label, libkn_KInt count);
                libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_presentation_DailyBarModel thiz, libkn_kref_kotlin_Any other);
                libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_presentation_DailyBarModel thiz);
                const char* (*toString)(libkn_kref_com_example_foodrescueteam_presentation_DailyBarModel thiz);
              } DailyBarModel;
              struct {
                libkn_KType* (*_type)(void);
                libkn_kref_com_example_foodrescueteam_presentation_HistoryRecordModel (*HistoryRecordModel)(const char* id, const char* foodName, libkn_kref_com_example_foodrescueteam_domain_model_RecordAction action, const char* subtitle, const char* timeText);
                libkn_kref_com_example_foodrescueteam_domain_model_RecordAction (*get_action)(libkn_kref_com_example_foodrescueteam_presentation_HistoryRecordModel thiz);
                const char* (*get_foodName)(libkn_kref_com_example_foodrescueteam_presentation_HistoryRecordModel thiz);
                const char* (*get_id)(libkn_kref_com_example_foodrescueteam_presentation_HistoryRecordModel thiz);
                const char* (*get_subtitle)(libkn_kref_com_example_foodrescueteam_presentation_HistoryRecordModel thiz);
                const char* (*get_timeText)(libkn_kref_com_example_foodrescueteam_presentation_HistoryRecordModel thiz);
                const char* (*component1)(libkn_kref_com_example_foodrescueteam_presentation_HistoryRecordModel thiz);
                const char* (*component2)(libkn_kref_com_example_foodrescueteam_presentation_HistoryRecordModel thiz);
                libkn_kref_com_example_foodrescueteam_domain_model_RecordAction (*component3)(libkn_kref_com_example_foodrescueteam_presentation_HistoryRecordModel thiz);
                const char* (*component4)(libkn_kref_com_example_foodrescueteam_presentation_HistoryRecordModel thiz);
                const char* (*component5)(libkn_kref_com_example_foodrescueteam_presentation_HistoryRecordModel thiz);
                libkn_kref_com_example_foodrescueteam_presentation_HistoryRecordModel (*copy)(libkn_kref_com_example_foodrescueteam_presentation_HistoryRecordModel thiz, const char* id, const char* foodName, libkn_kref_com_example_foodrescueteam_domain_model_RecordAction action, const char* subtitle, const char* timeText);
                libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_presentation_HistoryRecordModel thiz, libkn_kref_kotlin_Any other);
                libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_presentation_HistoryRecordModel thiz);
                const char* (*toString)(libkn_kref_com_example_foodrescueteam_presentation_HistoryRecordModel thiz);
              } HistoryRecordModel;
              struct {
                libkn_KType* (*_type)(void);
                libkn_kref_com_example_foodrescueteam_presentation_StatsUiState (*StatsUiState)(libkn_KBoolean hasAnyRecord, const char* monthLabel, libkn_KInt monthRescued, libkn_KInt monthDiscarded, libkn_kref_kotlin_Int rescueRatePercent, libkn_kref_kotlin_collections_List last7Days, libkn_kref_kotlin_collections_List history);
                libkn_KBoolean (*get_hasAnyRecord)(libkn_kref_com_example_foodrescueteam_presentation_StatsUiState thiz);
                libkn_kref_kotlin_collections_List (*get_history)(libkn_kref_com_example_foodrescueteam_presentation_StatsUiState thiz);
                libkn_kref_kotlin_collections_List (*get_last7Days)(libkn_kref_com_example_foodrescueteam_presentation_StatsUiState thiz);
                libkn_KInt (*get_monthDiscarded)(libkn_kref_com_example_foodrescueteam_presentation_StatsUiState thiz);
                const char* (*get_monthLabel)(libkn_kref_com_example_foodrescueteam_presentation_StatsUiState thiz);
                libkn_KInt (*get_monthRescued)(libkn_kref_com_example_foodrescueteam_presentation_StatsUiState thiz);
                libkn_kref_kotlin_Int (*get_rescueRatePercent)(libkn_kref_com_example_foodrescueteam_presentation_StatsUiState thiz);
                libkn_KBoolean (*component1)(libkn_kref_com_example_foodrescueteam_presentation_StatsUiState thiz);
                const char* (*component2)(libkn_kref_com_example_foodrescueteam_presentation_StatsUiState thiz);
                libkn_KInt (*component3)(libkn_kref_com_example_foodrescueteam_presentation_StatsUiState thiz);
                libkn_KInt (*component4)(libkn_kref_com_example_foodrescueteam_presentation_StatsUiState thiz);
                libkn_kref_kotlin_Int (*component5)(libkn_kref_com_example_foodrescueteam_presentation_StatsUiState thiz);
                libkn_kref_kotlin_collections_List (*component6)(libkn_kref_com_example_foodrescueteam_presentation_StatsUiState thiz);
                libkn_kref_kotlin_collections_List (*component7)(libkn_kref_com_example_foodrescueteam_presentation_StatsUiState thiz);
                libkn_kref_com_example_foodrescueteam_presentation_StatsUiState (*copy)(libkn_kref_com_example_foodrescueteam_presentation_StatsUiState thiz, libkn_KBoolean hasAnyRecord, const char* monthLabel, libkn_KInt monthRescued, libkn_KInt monthDiscarded, libkn_kref_kotlin_Int rescueRatePercent, libkn_kref_kotlin_collections_List last7Days, libkn_kref_kotlin_collections_List history);
                libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_presentation_StatsUiState thiz, libkn_kref_kotlin_Any other);
                libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_presentation_StatsUiState thiz);
                const char* (*toString)(libkn_kref_com_example_foodrescueteam_presentation_StatsUiState thiz);
              } StatsUiState;
              struct {
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_presentation_SettingsConfirm_ClearCache (*_instance)();
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_presentation_SettingsConfirm_ClearCache thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_presentation_SettingsConfirm_ClearCache thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_presentation_SettingsConfirm_ClearCache thiz);
                } ClearCache;
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_presentation_SettingsConfirm_RestoreDemo (*_instance)();
                  libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_presentation_SettingsConfirm_RestoreDemo thiz, libkn_kref_kotlin_Any other);
                  libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_presentation_SettingsConfirm_RestoreDemo thiz);
                  const char* (*toString)(libkn_kref_com_example_foodrescueteam_presentation_SettingsConfirm_RestoreDemo thiz);
                } RestoreDemo;
                libkn_KType* (*_type)(void);
              } SettingsConfirm;
              struct {
                libkn_KType* (*_type)(void);
                libkn_kref_com_example_foodrescueteam_presentation_SettingsUiState (*SettingsUiState)(libkn_KInt thresholdDays, libkn_kref_com_example_foodrescueteam_presentation_SettingsConfirm confirm, libkn_KBoolean busy);
                libkn_KBoolean (*get_busy)(libkn_kref_com_example_foodrescueteam_presentation_SettingsUiState thiz);
                libkn_kref_com_example_foodrescueteam_presentation_SettingsConfirm (*get_confirm)(libkn_kref_com_example_foodrescueteam_presentation_SettingsUiState thiz);
                libkn_KInt (*get_thresholdDays)(libkn_kref_com_example_foodrescueteam_presentation_SettingsUiState thiz);
                libkn_KInt (*component1)(libkn_kref_com_example_foodrescueteam_presentation_SettingsUiState thiz);
                libkn_kref_com_example_foodrescueteam_presentation_SettingsConfirm (*component2)(libkn_kref_com_example_foodrescueteam_presentation_SettingsUiState thiz);
                libkn_KBoolean (*component3)(libkn_kref_com_example_foodrescueteam_presentation_SettingsUiState thiz);
                libkn_kref_com_example_foodrescueteam_presentation_SettingsUiState (*copy)(libkn_kref_com_example_foodrescueteam_presentation_SettingsUiState thiz, libkn_KInt thresholdDays, libkn_kref_com_example_foodrescueteam_presentation_SettingsConfirm confirm, libkn_KBoolean busy);
                libkn_KBoolean (*equals)(libkn_kref_com_example_foodrescueteam_presentation_SettingsUiState thiz, libkn_kref_kotlin_Any other);
                libkn_KInt (*hashCode)(libkn_kref_com_example_foodrescueteam_presentation_SettingsUiState thiz);
                const char* (*toString)(libkn_kref_com_example_foodrescueteam_presentation_SettingsUiState thiz);
              } SettingsUiState;
            } presentation;
            struct {
              struct {
                libkn_kref_kotlin_Pair (*countdownColors)(libkn_KLong daysLeft);
              } components;
              struct {
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_ui_theme_AppPalette (*_instance)();
                  libkn_KULong (*get_Amber)(libkn_kref_com_example_foodrescueteam_ui_theme_AppPalette thiz);
                  libkn_KULong (*get_AmberDark)(libkn_kref_com_example_foodrescueteam_ui_theme_AppPalette thiz);
                  libkn_KULong (*get_AmberSoft)(libkn_kref_com_example_foodrescueteam_ui_theme_AppPalette thiz);
                  libkn_KULong (*get_Background)(libkn_kref_com_example_foodrescueteam_ui_theme_AppPalette thiz);
                  libkn_KULong (*get_Blue)(libkn_kref_com_example_foodrescueteam_ui_theme_AppPalette thiz);
                  libkn_KULong (*get_BlueSoft)(libkn_kref_com_example_foodrescueteam_ui_theme_AppPalette thiz);
                  libkn_KULong (*get_Card)(libkn_kref_com_example_foodrescueteam_ui_theme_AppPalette thiz);
                  libkn_KULong (*get_Ink)(libkn_kref_com_example_foodrescueteam_ui_theme_AppPalette thiz);
                  libkn_KULong (*get_InkFaint)(libkn_kref_com_example_foodrescueteam_ui_theme_AppPalette thiz);
                  libkn_KULong (*get_InkSoft)(libkn_kref_com_example_foodrescueteam_ui_theme_AppPalette thiz);
                  libkn_KULong (*get_Line)(libkn_kref_com_example_foodrescueteam_ui_theme_AppPalette thiz);
                  libkn_KULong (*get_Primary)(libkn_kref_com_example_foodrescueteam_ui_theme_AppPalette thiz);
                  libkn_KULong (*get_PrimaryDeep)(libkn_kref_com_example_foodrescueteam_ui_theme_AppPalette thiz);
                  libkn_KULong (*get_PrimaryMist)(libkn_kref_com_example_foodrescueteam_ui_theme_AppPalette thiz);
                  libkn_KULong (*get_PrimarySoft)(libkn_kref_com_example_foodrescueteam_ui_theme_AppPalette thiz);
                  libkn_KULong (*get_Red)(libkn_kref_com_example_foodrescueteam_ui_theme_AppPalette thiz);
                  libkn_KULong (*get_RedDark)(libkn_kref_com_example_foodrescueteam_ui_theme_AppPalette thiz);
                  libkn_KULong (*get_RedSoft)(libkn_kref_com_example_foodrescueteam_ui_theme_AppPalette thiz);
                  libkn_KULong (*get_SoftSurface)(libkn_kref_com_example_foodrescueteam_ui_theme_AppPalette thiz);
                } AppPalette;
              } theme;
            } ui;
            struct {
              struct {
                libkn_KType* (*_type)(void);
                libkn_kref_com_example_foodrescueteam_util_Formatters (*_instance)();
                const char* (*dateTime)(libkn_kref_com_example_foodrescueteam_util_Formatters thiz, libkn_KLong epochMillis, libkn_kref_kotlin_Function1 parts);
                const char* (*quantity)(libkn_kref_com_example_foodrescueteam_util_Formatters thiz, libkn_KDouble value);
                const char* (*shortDateTime)(libkn_kref_com_example_foodrescueteam_util_Formatters thiz, libkn_KLong epochMillis, libkn_kref_kotlin_Function1 parts);
              } Formatters;
              struct {
                libkn_KType* (*_type)(void);
                libkn_kref_com_example_foodrescueteam_util_Base64 (*_instance)();
                libkn_kref_kotlin_ByteArray (*decode)(libkn_kref_com_example_foodrescueteam_util_Base64 thiz, const char* text);
                const char* (*encode)(libkn_kref_com_example_foodrescueteam_util_Base64 thiz, libkn_kref_kotlin_ByteArray bytes);
              } Base64;
              struct {
                struct {
                  libkn_KType* (*_type)(void);
                  libkn_kref_com_example_foodrescueteam_util_ImageLoader_Companion (*_instance)();
                } Companion;
                libkn_KType* (*_type)(void);
                libkn_kref_com_example_foodrescueteam_util_ImageLoader (*ImageLoader)(libkn_kref_com_example_foodrescueteam_platform_HttpEngine httpEngine);
              } ImageLoader;
              struct {
                libkn_KType* (*_type)(void);
                libkn_kref_com_example_foodrescueteam_util_UrlEncode (*_instance)();
                const char* (*encodeComponent)(libkn_kref_com_example_foodrescueteam_util_UrlEncode thiz, const char* text);
              } UrlEncode;
            } util;
            void* (*MainArkUIViewController_)(void* env);
          } foodrescueteam;
        } example;
      } com;
      struct {
        struct {
          struct {
            struct {
              struct {
                libkn_KInt (*composeOhosRendererBackendId)();
              } generated;
            } ohos;
          } compose;
        } jetbrains;
      } org;
      struct {
        struct {
          struct {
            struct {
              struct {
                void (*InitJsRenderNodeContext_)(void* env, void* nodeConstructor, void* statusModifyConstructor, libkn_KDouble ratio, libkn_KBoolean fixed);
                void (*_Export_ArkUIViewController_aboutToAppear)(void* controllerRef);
                void (*_Export_ArkUIViewController_aboutToDisappear)(void* controllerRef);
                libkn_KLong (*_Export_ArkUIViewController_acquireLifecycleLimit)(void* controllerRef, libkn_KInt maxStateOrdinal);
                void (*_Export_ArkUIViewController_cancelSyncRefresh)(void* controllerRef, libkn_KInt refreshId);
                libkn_KBoolean (*_Export_ArkUIViewController_dispatchComposeKeyEvent)(void* controllerRef, libkn_KLong keyCode, libkn_KInt nativeAction, libkn_KLong modifierKeyStates);
                libkn_KBoolean (*_Export_ArkUIViewController_dispatchComposeMouseEvent)(void* controllerRef, void* nativeMouseEvent);
                libkn_KBoolean (*_Export_ArkUIViewController_dispatchComposePinchEvent)(void* controllerRef, void* nativePinchEvent);
                void (*_Export_ArkUIViewController_dispatchHoverEvent)(void* controllerRef);
                void (*_Export_ArkUIViewController_dispatchMouseEvent)(void* controllerRef);
                libkn_KBoolean (*_Export_ArkUIViewController_dispatchTouchEvent)(void* controllerRef, void* nativeTouchEvent, libkn_KBoolean ignoreInteropView);
                void (*_Export_ArkUIViewController_draw)(void* controllerRef, void* canvas);
                libkn_KInt (*_Export_ArkUIViewController_findNodeIdAt)(void* controllerRef, libkn_KFloat x, libkn_KFloat y);
                const char* (*_Export_ArkUIViewController_getId)(void* controllerRef);
                void* (*_Export_ArkUIViewController_getJsNode)(void* controllerRef);
                void* (*_Export_ArkUIViewController_getXComponentRender)(void* controllerRef);
                void (*_Export_ArkUIViewController_initFusionRendererNode)(void* controllerRef, libkn_KBoolean enableCApi, void* rootContent, void* frameMgr);
                void (*_Export_ArkUIViewController_initFusionRendererNodePreComposed)(void* controllerRef, libkn_KBoolean enableCApi, void* rootContent, void* frameMgr, libkn_KBoolean isPreCompose);
                void (*_Export_ArkUIViewController_keyboardWillHide)(void* controllerRef);
                void (*_Export_ArkUIViewController_keyboardWillShow)(void* controllerRef, libkn_KFloat keyboardHeight);
                libkn_KBoolean (*_Export_ArkUIViewController_onBackPress)(void* controllerRef);
                void (*_Export_ArkUIViewController_onConfigurationUpdate)(void* controllerRef);
                void (*_Export_ArkUIViewController_onFinalize)(void* controllerRef);
                void (*_Export_ArkUIViewController_onFocusEvent)(void* controllerRef);
                void (*_Export_ArkUIViewController_onFrame)(void* controllerRef, libkn_KLong timestamp, libkn_KLong targetTimestamp);
                void (*_Export_ArkUIViewController_onIdle)(void* controllerRef, libkn_KLong timeLeft);
                void (*_Export_ArkUIViewController_onKeyEvent)(void* controllerRef);
                void (*_Export_ArkUIViewController_onPageHide)(void* controllerRef);
                void (*_Export_ArkUIViewController_onPageShow)(void* controllerRef);
                libkn_KInt (*_Export_ArkUIViewController_onSurfaceChanged)(void* controllerRef, libkn_KInt width, libkn_KInt height);
                void (*_Export_ArkUIViewController_onSurfaceCreated)(void* controllerRef, void* xcomponentPtr, libkn_KInt width, libkn_KInt height);
                void (*_Export_ArkUIViewController_onSurfaceDestroyed)(void* controllerRef);
                void (*_Export_ArkUIViewController_onSurfaceHide)(void* controllerRef);
                void (*_Export_ArkUIViewController_onSurfaceShow)(void* controllerRef);
                void (*_Export_ArkUIViewController_releaseLifecycleLimit)(void* controllerRef, libkn_KLong token);
                libkn_KInt (*_Export_ArkUIViewController_requestSyncRefresh)(void* controllerRef);
                const char* (*_Export_ArkUIViewController_sendMessage)(void* controllerRef, const char* type, const char* message);
                void (*_Export_ArkUIViewController_setContext)(void* controllerRef, void* context);
                void (*_Export_ArkUIViewController_setEnv)(void* controllerRef, void* env);
                void (*_Export_ArkUIViewController_setFusionRendererRootNode)(void* controllerRef, void* rootFrameNode, void* uiContext);
                void (*_Export_ArkUIViewController_setId)(void* controllerRef, const char* id);
                void (*_Export_ArkUIViewController_setLocaleAndStringProvider)(void* controllerRef, void* provider);
                void (*_Export_ArkUIViewController_setMessenger)(void* controllerRef, void* messenger);
                void (*_Export_ArkUIViewController_setRendererBackendId)(void* controllerRef, libkn_KInt backendId);
                void (*_Export_ArkUIViewController_setRootView)(void* controllerRef, void* backRootView, void* foreRootView, void* touchableRootView);
                void (*_Export_ArkUIViewController_setUIContext)(void* controllerRef, void* uiContext);
                void (*_Export_ArkUIViewController_setXComponentRender)(void* controllerRef, void* render);
                void (*_Export_LowMemoryMonitor_notifyLowMemoryFromHost)(libkn_KInt rawLevel);
                libkn_KFloat (*_Export_ArkUIViewController_consumeOuterScroll)(void* controllerRef, libkn_KFloat offsetVp, libkn_KInt sourceInt);
                void (*_Export_ArkUIViewController_setNestedScrollInterop)(void* controllerRef, void* interop);
                void (*_Export_ArkUIViewController_setParentScrollBridge)(void* controllerRef, void* scroller);
                void (*_Export_ArkUIViewInitializer_init)(void* env, void* exports);
              } arkui;
            } ui;
          } export_;
        } compose;
      } androidx;
    } root;
  } kotlin;
} libkn_ExportedSymbols;
extern libkn_ExportedSymbols* libkn_symbols(void);
#ifdef __cplusplus
}  /* extern "C" */
#endif
#endif  /* KONAN_LIBKN_H */
