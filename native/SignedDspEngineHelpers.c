#include "SignedDspRuntime.h"

#include <stdatomic.h>

static _Atomic(BWDspFirHelper) fir_helper;
static _Atomic(BWDspExternDataHelper) extern_data_helper;

bool BWDspProgramRegisterFirHelper(BWDspFirHelper helper) {
    if (!helper)
        return false;
    BWDspFirHelper expected = NULL;
    return atomic_compare_exchange_strong(&fir_helper, &expected, helper) || expected == helper;
}

bool BWDspProgramHasFirHelper(void) {
    return atomic_load(&fir_helper) != NULL;
}

float nitro_fir_lookup_mono(int32_t sub_sample_position, float *buffer, int32_t offset) {
    BWDspFirHelper helper = atomic_load(&fir_helper);
    return helper ? helper(sub_sample_position, buffer, offset) : 0;
}

bool BWDspProgramRegisterExternDataHelper(BWDspExternDataHelper helper) {
    if (!helper)
        return false;
    BWDspExternDataHelper expected = NULL;
    return atomic_compare_exchange_strong(&extern_data_helper, &expected, helper) || expected == helper;
}

bool BWDspProgramHasExternDataHelper(void) {
    return atomic_load(&extern_data_helper) != NULL;
}

void *nitro_extern_data(const void *resource_id, uint64_t length) {
    BWDspExternDataHelper helper = atomic_load(&extern_data_helper);
    return helper ? helper(resource_id, length) : NULL;
}
