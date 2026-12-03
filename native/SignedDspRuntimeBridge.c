#include "SignedDspRuntimeBridge.h"
#include "SignedDspRuntime.h"

#include <CommonCrypto/CommonDigest.h>
#include <pthread.h>
#include <stdatomic.h>
#include <stdint.h>
#include <stdio.h>
#include <string.h>
#include <unistd.h>

// The app's native compiler function pointers carry no context. These compiled
// callbacks encode a slot in their ordinary, signed instructions. Slot entries
// are immutable once published, and calling one requires neither a lock nor an
// address lookup. The stock engine can retain callbacks for the process lifetime.
enum { SLOT_COUNT = 1024, SYMBOL_LIMIT = 256 };
// In stock Nitro process functions, 1 is the result of should_process=false.
enum { NITRO_PROCESS_STOP = 1 };

typedef enum {
    MONO_CTOR, MONO_DTOR, CTOR, DTOR, START, STOP, MONO_SIZEOF, SIZEOF,
    PROCESS, RESET, INIT_OUTPUTS, STATIC_INIT, STATIC_DEINIT, ROLE_COUNT
} Role;

typedef struct {
    unsigned char digest[CC_SHA256_DIGEST_LENGTH];
    _Atomic(BWDspProgram *) program;
    atomic_bool failed;
    uint64_t state_size;
    const BWDspEntry *entry[ROLE_COUNT];
    BWSignedDspSymbols callbacks;
} Processor;

static Processor processors[SLOT_COUNT];
static size_t processor_count;
static pthread_mutex_t registry_mutex = PTHREAD_MUTEX_INITIALIZER;

static uint64_t invoke(unsigned slot, Role role, const uint64_t *arguments, size_t count) {
    Processor *processor = &processors[slot];
    BWDspProgram *program = atomic_load_explicit(&processor->program, memory_order_acquire);
    if (role == SIZEOF) return processor->state_size;
    if (role == PROCESS && atomic_load_explicit(&processor->failed, memory_order_relaxed))
        return NITRO_PROCESS_STOP;
    uint64_t result = 0;
    if (!BWDspProgramCall(program, processor->entry[role], arguments, count, &result)) {
        if (!atomic_exchange_explicit(&processor->failed, true, memory_order_relaxed)) {
            static const char message[] = "Signed DSP interpreter callback failed; processor disabled\n";
            (void)write(STDERR_FILENO, message, sizeof(message) - 1);
        }
        return role == PROCESS ? NITRO_PROCESS_STOP : 0;
    }
    return result;
}

#define DECLARE_SLOT(H, L) \
    static void ctor_##H##L(void *state, void *mono, void *shared) { \
        const uint64_t args[] = {(uintptr_t)state, (uintptr_t)mono, (uintptr_t)shared}; \
        invoke(0x##H##L, CTOR, args, 3); \
    } \
    static void dtor_##H##L(void *state) { \
        const uint64_t args[] = {(uintptr_t)state}; \
        invoke(0x##H##L, DTOR, args, 1); \
    } \
    static void start_##H##L(void *state, int32_t reason) { \
        const uint64_t args[] = {(uintptr_t)state, (uint32_t)reason}; \
        invoke(0x##H##L, START, args, 2); \
    } \
    static void stop_##H##L(void *state) { \
        const uint64_t args[] = {(uintptr_t)state}; \
        invoke(0x##H##L, STOP, args, 1); \
    } \
    static uint64_t sizeof_##H##L(void) { \
        return invoke(0x##H##L, SIZEOF, NULL, 0); \
    } \
    static int32_t process_##H##L(void *state, const void *audio_in, uint64_t in_flags, \
                                void *audio_out, uint64_t *out_flags, \
                                const void *event_in, void *event_out) { \
        const uint64_t args[] = {(uintptr_t)state, (uintptr_t)audio_in, in_flags, \
            (uintptr_t)audio_out, (uintptr_t)out_flags, (uintptr_t)event_in, (uintptr_t)event_out}; \
        return (int32_t)invoke(0x##H##L, PROCESS, args, 7); \
    } \
    static void reset_##H##L(void *state) { \
        const uint64_t args[] = {(uintptr_t)state}; \
        invoke(0x##H##L, RESET, args, 1); \
    } \
    static void init_outputs_##H##L(void *state, void *output) { \
        const uint64_t args[] = {(uintptr_t)state, (uintptr_t)output}; \
        invoke(0x##H##L, INIT_OUTPUTS, args, 2); \
    } \
    static void static_init_##H##L(void) { invoke(0x##H##L, STATIC_INIT, NULL, 0); } \
    static void static_deinit_##H##L(void) { invoke(0x##H##L, STATIC_DEINIT, NULL, 0); }

#define SLOT_ROW(M, H) \
    M(H, 0) M(H, 1) M(H, 2) M(H, 3) M(H, 4) M(H, 5) M(H, 6) M(H, 7) \
    M(H, 8) M(H, 9) M(H, a) M(H, b) M(H, c) M(H, d) M(H, e) M(H, f)
#define SLOT_GROUP(M, H) \
    SLOT_ROW(M, H##0) SLOT_ROW(M, H##1) SLOT_ROW(M, H##2) SLOT_ROW(M, H##3) \
    SLOT_ROW(M, H##4) SLOT_ROW(M, H##5) SLOT_ROW(M, H##6) SLOT_ROW(M, H##7) \
    SLOT_ROW(M, H##8) SLOT_ROW(M, H##9) SLOT_ROW(M, H##a) SLOT_ROW(M, H##b) \
    SLOT_ROW(M, H##c) SLOT_ROW(M, H##d) SLOT_ROW(M, H##e) SLOT_ROW(M, H##f)
#define ALL_SLOTS(M) SLOT_GROUP(M, 0) SLOT_GROUP(M, 1) SLOT_GROUP(M, 2) SLOT_GROUP(M, 3)

ALL_SLOTS(DECLARE_SLOT)

#define SLOT_ADDRESSES(H, L) { \
    .ctor = (BWSignedDspFunction)ctor_##H##L, \
    .dtor = (BWSignedDspFunction)dtor_##H##L, \
    .start = (BWSignedDspFunction)start_##H##L, \
    .stop = (BWSignedDspFunction)stop_##H##L, \
    .sizeof_ = (BWSignedDspFunction)sizeof_##H##L, \
    .process = (BWSignedDspFunction)process_##H##L, \
    .reset = (BWSignedDspFunction)reset_##H##L, \
    .init_value_outports = (BWSignedDspFunction)init_outputs_##H##L, \
    .static_init = static_init_##H##L, \
    .static_deinit = static_deinit_##H##L, \
},

static const BWSignedDspSymbols signed_callbacks[] = {ALL_SLOTS(SLOT_ADDRESSES)};
_Static_assert(sizeof(signed_callbacks) / sizeof(signed_callbacks[0]) == SLOT_COUNT,
               "Slot numbering changed");

static const struct {
    const char *suffix;
    const char *signature;
    bool required;
} roles[] = {
    [MONO_CTOR] = {"_mono_ctor", NULL, false},
    [MONO_DTOR] = {"_mono_dtor", NULL, false},
    [CTOR] = {"_ctor", "vppp", true},
    [DTOR] = {"_dtor", "vp", true},
    [START] = {"_start", "vpw", false},
    [STOP] = {"_stop", "vp", false},
    [MONO_SIZEOF] = {"_mono_sizeof", NULL, false},
    [SIZEOF] = {"_sizeof", "q", true},
    [PROCESS] = {"_process", "wppqpppp", true},
    [RESET] = {"__reset", "vp", false},
    [INIT_OUTPUTS] = {"_init_value_outports", "vpp", false},
    [STATIC_INIT] = {"__nitro_static_init", "v", false},
    [STATIC_DEINIT] = {"__nitro_static_deinit", "v", false},
};

static bool component_prefix(const char *text, size_t size, char prefix[SYMBOL_LIMIT]) {
    const char *end = text + size;
    const char suffix[] = "_process";
    const char tag[] = "define external i32 @__NC";
    bool found = false;
    for (const char *line = text; line < end;) {
        const char *next = memchr(line, '\n', (size_t)(end - line));
        const char *finish = next ? next : end;
        if ((size_t)(finish - line) > sizeof(tag) && !memcmp(line, tag, sizeof(tag) - 1)) {
            const char *symbol = line + strlen("define external i32 @");
            const char *argument = memchr(symbol, '(', (size_t)(finish - symbol));
            if (argument && (size_t)(argument - symbol) > sizeof(suffix) - 1 &&
                !memcmp(argument - (sizeof(suffix) - 1), suffix, sizeof(suffix) - 1)) {
                size_t length = (size_t)(argument - symbol) - (sizeof(suffix) - 1);
                if (found || length >= SYMBOL_LIMIT) return false;
                memcpy(prefix, symbol, length);
                prefix[length] = '\0';
                found = true;
            }
        }
        line = next ? next + 1 : end;
    }
    return found;
}

static bool bind_entries(BWDspProgram *program, const char *prefix, Processor *processor,
                         char *error, size_t error_size) {
    for (size_t role = 0; role < ROLE_COUNT; ++role) {
        char name[SYMBOL_LIMIT + 32];
        snprintf(name, sizeof(name), "%s%s", role >= STATIC_INIT ? "" : prefix, roles[role].suffix);
        const BWDspEntry *entry = BWDspProgramResolve(program, name);
        if ((!entry && roles[role].required) ||
            (entry && (!roles[role].signature || !BWDspProgramCheckEntry(entry, roles[role].signature)))) {
            snprintf(error, error_size, "Unsupported callback ABI for %s", name);
            return false;
        }
        processor->entry[role] = entry;
    }
    return true;
}

const BWSignedDspSymbols *BWSignedDspRuntimeLookup(
    const void *ir, size_t ir_size, char *error, size_t error_size
) {
    if (!ir || ir_size > UINT32_MAX) {
        snprintf(error, error_size, "Invalid Nitro IR");
        return NULL;
    }
    unsigned char digest[CC_SHA256_DIGEST_LENGTH];
    CC_SHA256(ir, (CC_LONG)ir_size, digest);

    pthread_mutex_lock(&registry_mutex);
    for (size_t index = 0; index < processor_count; ++index) {
        if (!memcmp(digest, processors[index].digest, sizeof(digest))) {
            pthread_mutex_unlock(&registry_mutex);
            return &processors[index].callbacks;
        }
    }

    const BWSignedDspSymbols *result = NULL;
    char prefix[SYMBOL_LIMIT];
    if (processor_count == SLOT_COUNT) {
        snprintf(error, error_size, "Interpreter processor limit reached");
    } else if (!component_prefix(ir, ir_size, prefix)) {
        snprintf(error, error_size, "Expected one Nitro process callback");
    } else {
        Processor *processor = &processors[processor_count];
        BWDspProgram *program = BWDspProgramCreate(ir, ir_size, error, error_size);
        bool ready = program && bind_entries(program, prefix, processor, error, error_size);
        if (ready && !BWDspProgramCall(program, processor->entry[SIZEOF], NULL, 0,
                                       &processor->state_size)) {
            snprintf(error, error_size, "Could not evaluate Nitro state size");
            ready = false;
        }
        if (ready) {
            processor->callbacks = signed_callbacks[processor_count];
            if (!processor->entry[START]) processor->callbacks.start = NULL;
            if (!processor->entry[STOP]) processor->callbacks.stop = NULL;
            if (!processor->entry[RESET]) processor->callbacks.reset = NULL;
            if (!processor->entry[INIT_OUTPUTS]) processor->callbacks.init_value_outports = NULL;
            if (!processor->entry[STATIC_INIT]) processor->callbacks.static_init = NULL;
            if (!processor->entry[STATIC_DEINIT]) processor->callbacks.static_deinit = NULL;
            memcpy(processor->digest, digest, sizeof(digest));
            atomic_store_explicit(&processor->program, program, memory_order_release);
            processor_count++;
            result = &processor->callbacks;
        } else if (program) {
            BWDspProgramDestroy(program);
        }
    }
    pthread_mutex_unlock(&registry_mutex);
    return result;
}
