import com.bitwig.nitro.vP2;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;

/** Source identities observed for the original 6.1.7 compiler inputs. */
final class GridSourceProfile {
    enum Rule { TRANSFORM, CARRIER }

    private record Named(String digest, Rule rule) {}

    private static final Map<String, Named> ARCHIVE = Map.ofEntries(
        variant("mod_fx/frequency_shifter_module.nitro", "ce62607a4add4e956bab1ad7ac2850bc1d3bea7d473692871411b1bbe12f09dd"),
        variant("device/saturator/bwlpf.nitro", "2e063ab49bc16bd5b03a404dcb52e44daf7c259c77a4b4292990c0cd178fdd53"),
        variant("grid/shaper/diode_clipper.nitro", "4583a08c4e7a5d93e1f8ee60da53d09c71b8141ed561409d0eb73f8b4f709e0b"),
        variant("grid/shaper/howl.nitro", "f5952fe88845184a7a48070fdfca35272a923cdfe2f41cd1188b33200f872e69"),
        variant("grid/shaper/quantizer.nitro", "1cbe6986dbb33993662d47deed8719f1782bfb23496976f88a40cd95da21f090"),
        variant("mod_fx/pitch_shifter_module.nitro", "2cf20819fec1ea3d2a680ed967654c32d02992069caea2fd57bf2cda3be6d8e3"),
        variant("envelope/Pluck.nitro", "ad4478151a3afe00fcd71739b322426920dd3f87a2191edc40eb499b1cd678b5"),
        variant("grid/io/midi_cc_in.nitro", "b36abb95113f5dbb276403a7fb7668c1f962043818e3d86df2a93bd998dfd580"),
        variant("grid/io/note_out_plus.nitro", "1aaa157e0975a415637a49580895139610450911ea23ebf6db4580b48a412703"),
        Map.entry("sampler/grain_size_and_density.nitro",
            new Named("55f6ab1da63538dc5a8f69aa4f360ef904a53f601ed0d774656dfa35b1dcbb3a", Rule.CARRIER)),
        variant("lfo/sh_lfo/LFOPhasor.nitro", "eacde6f24e989a5579b07161fba8e094504692fda63f8486cf28fc52fba013b9"),
        Map.entry("grid/mix/merge.nitro", new Named("c83a9711d9ce8421f265c0314490815f6b5ac24be7adeec51cb3fc2443ef574e", Rule.CARRIER)),
        Map.entry("grid/mix/split.nitro", new Named("4250ded4fac4bcf8a00f5e4d8dae9a4e5684753c427cd1c88c7d475fa152ab75", Rule.CARRIER)),
        Map.entry("phase/grid_multi_phase.nitro", new Named("e57139eba720632f6c7bcd0e4580a2c651ad8c1c1bf0858ca957149623273086", Rule.CARRIER)),
        Map.entry("grid/pitch/grid_by_scale.nitro", new Named("d1dfb83fd2dde6136eff986323191230a925fb04b9b2493e40f852b65c29514e", Rule.CARRIER)),
        Map.entry("grid/pitch/grid_pitch_quantize.nitro", new Named("ac4dda1f13a6068ec26033d448ec18f1ccba2f8aa89c5a0b9a77ef5970f52a7a", Rule.CARRIER)),
        Map.entry("grid/pitch/grid_scale_steps.nitro", new Named("0c35d56a23b4029aa3dbee1816a978861390e6aa2bbe0834a95e6f1356ab5c3b", Rule.CARRIER)),
        variant("grid/mix/voice_stack_mixer.nitro", "a0d5e154d3fc9e14ca11d37b276144106695788bd9cb40ff76d536945148aae9"),
        variant("filter/comb.nitro", "8081ee4cec1598a716a37ec3241371bb6bbe935db38ba4f13273b3befc54b451"),
        variant("filter/Vowel.nitro", "3808c61b1f9dd3acd6c6ff718928dcd0c2a44f4daa069dceccbc62daf803ffd9"),
        variant("filter/APFBFilter.nitro", "64fe5865f51c630d0b81c838c04a9236498753ad140cc6220f7792ba3b069069"),
        variant("filter/ResoMon.nitro", "0c18ded26998900c5570d3558287bec73a0590d6860840a958556c0651e416ba"),
        variant("filter/VResFilter.nitro", "491cc86ecde7ee0cec2641ac250b9b9c7e64e3b647988ff4b905730ee0a66cd6"),
        Map.entry("device/saturator/crippel.nitro", new Named("6c76712def3c34c0f2ff2052c5f172a1c961fe064dfbdcd2e7b3110423fb4f63", Rule.CARRIER)),
        Map.entry("grid/lfo/grid_wavetable_lfo_table_index.nitro", new Named("d50601953b65101300fa396ec80187d148847fd7f01ab59176b79871be0e0b19", Rule.CARRIER)),
        Map.entry("grid/phase/step_access.nitro", new Named("0adaeb9cff508dd819cc0a215f5806bee738d9fee626995c86ff353728a573b6", Rule.CARRIER)),
        Map.entry("sampler/grid_note_in.nitro", new Named("8de42c2800410b64d3638334ba3509fcbc4552f2a2d37de3a4dc02862540c636", Rule.CARRIER)),
        Map.entry("mod_fx/chorus_module.nitro", new Named("0197de46445bbe26d0201a6a58c61fad330e9a64cbc97d30249b1362485d17ab", Rule.CARRIER)),
        Map.entry("math/multiply.nitro", new Named("163e0d4f0e8ec3d7fc1e37a6fa90121b7d9fe7c9a0fb07ba46bccc5f44b0b7a2", Rule.CARRIER)),
        Map.entry("grid/mix/grid_amp_and_pan.nitro", new Named("665f6c8bb8633995caf6201d3078dc5693f318f4d24e4a1e689f53fa2978a1dd", Rule.CARRIER)),
        Map.entry("grid/io/note_thru_merge.nitro", new Named("bf0bb732f1e85153331597fbcbbf6fa51731f223de96129b783010c5676246f2", Rule.CARRIER)),
        Map.entry("polymer/polymer_poly_logic.nitro", new Named("e724546481637cd6e5d7ddb071b6ea35a5ddfcec34c61858c6d5cfc2ae7be44a", Rule.CARRIER)),
        Map.entry("mix/mix.nitro", new Named("69c29d545dc0362c14f6c4a612601446de50a56748d1dc7bdcdcd81a721a2639", Rule.CARRIER)),
        Map.entry("math/add.nitro", new Named("c67fe43ac70574dea3149aabed13ab8135a936f85621030f8b5eb61cff4bf356", Rule.CARRIER)),
        Map.entry("grid/routing/select_when_poly.nitro", new Named("e9dd38077eb67c999c7e058bc9cfdad112c4f4fd83f7484a9bd26c678a612381", Rule.CARRIER)),
        variant("filter/LDLPF.nitro", "8caeed0fb052e89ceac6d019c59a861b13cfdf34701b3740cf6442cadc767f7d"),
        variant("filter/xpander.nitro", "2400a46dc7c56dd2d59e6c601d71f9d0cc5cb49bf7db014c08215c6dce0cc803"),
        variant("filter/GrandLPF.nitro", "e5356b58a99e6f9e4f6913e765df622e8822078c8bcdd6faa5fe7eea8fe5265c"),
        variant("filter/SallenKey.nitro", "d571cc1b54505a3396b585afaa8f5ade98281b598d6f976d764abfc808cb5f71"),
        variant("grid/oscillators/grid_bite.nitro", "42d283633f66e78393dcacfe8a7c54c10b380914deaf6adfb847958e34eada32"),
        variant("grid/oscillators/grid_sub4.nitro", "5e16c090e721b9e9f9dd6353700bfc50015cca175b41ced1aa2ed5fa6edae276"),
        variant("grid/oscillators/grid_swarm4.nitro", "90be7b60bdb1a3f98c5901f906c5585d34ed916af5055f5d108f1b7fe5f641ba"),
        variant("filter/SVF.nitro", "39c9459a84113509fb9ff4f5ff8ac09d9d28964fcbde5fbfa16a897671b50719"),
        variant("filter/Dome.nitro", "addf6290fe2b0c8f55e224e670d7716093f0be9c75a8d916c29e6e8a95d4221f"),
        Map.entry("filter/high_cut.nitro",
            new Named("7c65a0b87c818a867e39d43e876bc6337463cc3253ca2a7b30230c5bb0218596", Rule.CARRIER)),
        Map.entry("grid/delay/grid_long_delay_time.nitro",
            new Named("2db3d5b156f33bc54541bc32fa2ee260c00501b90388fa298586a763336f3dcc", Rule.CARRIER)),
        variant("grid/logic/logic_delay.nitro", "16aaab651835704a6c014cabb6c625c6e0b811602b4d3ef01ecde21d684e71d5"),
        variant("grid/level/grid_average.nitro", "d5d253babcf03c8e22e1d8652c7b5a4237fb46bd68b8521f5eec758c1b3bc775"),
        variant("grid/level/shift_register.nitro", "9498f6438f849eecde00d71bc363262a920d01559eb9357ba66fb223a7105915"),
        variant("grid/data/accent_stepper.nitro", "c4c22645f8b16d27588b9c401c41b961b213238c44f9d9d451f0622196a16ce2"),
        variant("grid/data/gate_stepper.nitro", "a1ccaea0de3c4524363abc75525a468a0b23599d2dddfb5aea12d0ea8652331e"),
        variant("grid/data/pitch_stepper.nitro", "8f1ee3a951fd96d6213cdb65fb84f1ef0924f9bb0053d9f407a1af8bb1c079ae"),
        variant("grid/phase/grid_stepper.nitro", "4321c61bd53dfad6d13bf73e31b4ae867672a696550d395f620ae84ded30e5de"),
        Map.entry("grid/mix/grid_mixer.nitro",
            new Named("842f9dc72cc28b60c1e94537cbe21fbed8e1e20daf581a0c2239c0bf47ab4106", Rule.CARRIER)),
        Map.entry("grid/mix/grid_toggle.nitro",
            new Named("93e4cb0dd968194705a92711cd41032587be50e9bdf336023f4bbb5aee26208a", Rule.CARRIER)),
        Map.entry("grid/mix/grid_toggle_in.nitro",
            new Named("514ce0de9624dc63742e362793103a5f71ab60e00779e04eb343d615d549fce5", Rule.CARRIER)),
        Map.entry("grid/mix/grid_toggle_out.nitro",
            new Named("dc06f7775e23cda0878c67cbdcb2905366359345e384e96134184c18ae733a48", Rule.CARRIER)),
        Map.entry("dummy_component.nitro",
            new Named("931fc2b993d17abb0a2fcb94a1fc3d12cd67e0f277577ff76865825578b9e7af", Rule.CARRIER)),
        variant("mod_fx/flanger_module.nitro", "bebb2566435b6e1119b17430f37cf5cf3b44ad1a98ed3fdae187e18c59f9a1ed"),
        variant("envelope/grid_ad.nitro", "16f3209e2dc2aaf550c6131a422d239f0c17a4aa488858dd86e9932637ede773"),
        variant("envelope/grid_ar.nitro", "c044f0237f25b8d47d23bc0ee726639d65527486a6bd9a3558e4913de67c8efc"),
        variant("envelope/grid_adsr.nitro", "e630faed6d3889f9cf1607be08fc4519eb22b7b51aba6a7218267ce694324330"),
        variant("grid/delay/grid_allpass_delay.nitro", "c689111d24f7c82404493750841bc8b03962917f485176d1a5d4888cc571b185"),
        variant("grid/delay/grid_delay.nitro", "c6ed90f6b01c61b3f0636232a5a0b79618b05753fa83e3c6dff30258733ee337"),
        variant("grid/delay/grid_mod_delay.nitro", "d04b4cf9ae56dc28cbf2521a5ba23985ba432bb63e79ae5b6b5929a901e56255"),
        variant("mod_fx/phaser_module.nitro", "96c1433cd85c748877ee16a53dad468ec2f6a010b3641c8896897fef11002669"),
        variant("grid/io/trigger_merge.nitro", "c65bf54db69992bb57bbd4328498574c94bf658fed5e9e56ec045a73e89d9a44"),
        Map.entry("grid/gate/grid_gate_merge.nitro",
            new Named("f62e41745175162acb27493b5d923aaa07dbee5659eed9e09673485ffffb0162", Rule.CARRIER)),
        Map.entry("grid/voice_logic/grid_mute_when_stopped.nitro",
            new Named("282ed15c32c36320e47a989fea901c5d9e80b5e9e87d9e9a2ec34bae35bb3c1e", Rule.CARRIER)),
        variant("grid/logic/clock_divide.nitro", "d8ea4b572c83aa20730543c507012a64be624cad78ae7fc40f03ebcbbbfc30e5"),
        variant("grid/oscillators/grid_phase1.nitro", "f0c9172e35da0a6ec9b3a77258e6f69e392db26241d3e2c4de19920ca0216e48"),
        variant("grid/oscillators/grid_pulse4.nitro", "fd94695c8a1ea86a8edf437c9e6aaeb33e182ab039a9c9b74ce1a1d7c991a8a3"),
        variant("grid/oscillators/grid_saw4.nitro", "6538aeac6060c3b6eaadaff11fe55b64dd7c541bfc74cb989f08857e0c670894"),
        variant("grid/oscillators/grid_sine4.nitro", "a872a4017a8b0b3ce71372b79682f701adc11cfa3070e334111c6a44aacdb02f"),
        variant("grid/oscillators/grid_tri4.nitro", "e4cbc986712ffa08a1a857619d4fd992fbb9540fb7cf70cf28a57e1e8cd26e28"),
        variant("grid/oscillators/grid_union.nitro", "069d8cab8374f8d26258644dd97ebdc43fea3829bb7423371362f8b288482f7f"),
        Map.entry("grid/voice_logic/grid_poly_logic.nitro",
            new Named("942dc897dc3f9078863d88af4ab2c909f725993575491f7239d1321a4f5089b5", Rule.CARRIER)),
        variant("grid/shaper/distortion.nitro", "357be02a8216a8132bcca833cdf0cefa5764a698667a5862a38b3d0fd2961235"),
        variant("grid/shaper/drunk_clip.nitro", "8c4dc1fcdd9bf1909f0f97d268e71c4695c276eaae71f4bf09ecea90a93918bc"),
        variant("grid/shaper/e_clip.nitro", "1b61aae4201035bf8c27b824549476a599f2170b31c7be62f0807949cb5418ef"),
        variant("grid/shaper/gentle_fold.nitro", "1db1e2ab577521a3dcdabd322fc043c0feaea0b8d8b30ec6642edb601f3b88dc"),
        variant("grid/shaper/hardclip2.nitro", "ea3284c29c98aa26e4574ef6b997b5c063c1a41438a7e93809f0bce0b8e83053"),
        variant("grid/shaper/rectifier.nitro", "30819ffe29869024316ba7cbcf9ec9a115a8d79e9547416d5b305f71ca571cc6"),
        variant("grid/shaper/s_clip.nitro", "07e7143dd3d99d87d4a5b3961c9540fdbecb3263f249c7b72676949dd42431a8"),
        variant("grid/shaper/wavefolder.nitro", "73aa6d7808aca57c49cb34c09c9735974a9a5bd1740168e0526409aaf3770ff0"),
        variant("grid/phase/grid_phasor.nitro", "864a4f86a29017b0fef3f7298d934a733dc5f8b7a754165732a5d0a71bd11e5d"),
        variant("grid/phase/grid_phasor_pm.nitro", "0e7d1151cd98fb7fa8e1c313ee169a8ba8f77c6b62ec06c4fc4c16ba1530e9d2"),
        variant("grid/phase/grid_phase_counter.nitro", "d2424c255e86536839f69a17e713994ff21b44585a45b3f19c01691262d6ba77"),
        variant("grid/lfo/phasor.nitro", "0d4048c034d4ec9fb366311de56d8bc744f5433b7ce75f5274c10e492d967bcf"),
        variant("filter/BWLPF.nitro", "fac3170c9e1ff9d916d36e30e969aaa9141c1c8f0410132944bb14733aa9a755"),
        variant("filter/BWHPF.nitro", "f9099e715340d30f17411dbe247112794de4e23d52e242d79ee7efdc17d1f964"),
        variant("filter/BWAPF.nitro", "0115c734c9f9fd3d1605ce6121c949a5f92cff07a73daa7d4105e963c8026f13"),
        variant("filter/LR2.nitro", "0c41c4fa2c9e687c33d4fa3eac7e9768f94e6859951e0232a5eb263d59d77cf6"),
        variant("filter/LR3.nitro", "5e3f936e9c24fba001718e829ea6ebe2b8ecd1657970474c888543a7af20c4ed"),
        variant("grid/voice_logic/grid_lifetimer.nitro", "1c640364de4c7cc9cdce4f5a8f0f547d75c6f25c6ea2cbda4120d1fcbbd60847"),
        variant("grid/expressions/grid_gain_expression.nitro", "3cd1e137c8a138e898d7a6257cb123878dc0b0e521aa1e8a07158620b7dce69a"),
        variant("grid/expressions/grid_pan_expression.nitro", "2194ab94710048493219eb560dbd8b9ba7d15b1f876701868f3bff163b611a86"),
        Map.entry("device/saturator/pre.nitro",
            new Named("325e415c272374b01bc2ede043f32229b3e808d2e20d5ccd5641a63e74d636ca", Rule.CARRIER)),
        Map.entry("grid/data/pulse.nitro",
            new Named("c5cc1912cde2d2aa69321ce6a73eea98344c55a8cc978d098722230d7e1eb8c6", Rule.CARRIER)),
        Map.entry("grid/data/saw.nitro",
            new Named("c00d83e553d6953fce5b48c4971eff7403add6940f03a17754c78df209fb9807", Rule.CARRIER)),
        Map.entry("grid/data/sine.nitro",
            new Named("03a33c65280b02289e093fbf202c3443d79a7ec8a44602aae1d374c515a99c19", Rule.CARRIER)),
        Map.entry("grid/data/triangle.nitro",
            new Named("ab6ba21986606f0fefd727003d9c2ae200efb792b9626ecd2d81f8bab841da2d", Rule.CARRIER)),
        Map.entry("grid/data/triggers.nitro",
            new Named("38bb9a470663475140654406dd76b30049fd4529fec9a35832d799945b66a49a", Rule.CARRIER)),
        Map.entry("grid/data/window.nitro",
            new Named("e3fadbed8a1d90e029c234df96266e638135e718bfb22d86ff99d65b944a2561", Rule.CARRIER)),
        Map.entry("grid/level/grid_level_bend.nitro",
            new Named("6cdb7596ad614db0e6a765e2f064b986515889930bd33dc4e9521a1da4f05bc4", Rule.CARRIER)),
        Map.entry("grid/level/grid_level_pinch.nitro",
            new Named("2d9481fcf7630aaf029f8c7202574223ffe5855ac9c0f1f269d26b9d4400e761", Rule.CARRIER)),
        Map.entry("grid/mix/grid_pan.nitro",
            new Named("de6fd1c29afc3c76c0e23718dda7d3fd23ad31c0f55e1ef6113610d354b4cda0", Rule.CARRIER)),
        Map.entry("grid/phase/grid_phase_bend.nitro",
            new Named("0f70a3d40668ca259a9425ac7d109648f55c2c4c7713fc793e21a12aa92bd59d", Rule.CARRIER)),
        Map.entry("grid/phase/grid_phase_in.nitro",
            new Named("10a102be45c5f11efc3dcaf6591647dfa792eff4b8c09b8d6091015e2c68c9fe", Rule.CARRIER)),
        Map.entry("grid/phase/grid_phase_pinch.nitro",
            new Named("1ddb9329c0fca5446f10f6a79fcd7b3114e639d874f9be71f4edd92633f0eb69", Rule.CARRIER)),
        Map.entry("grid/phase/grid_phase_skew.nitro",
            new Named("48042f608d909e0014630abcbed6f9448d84442b44acd1749f67958863b666fb", Rule.CARRIER)),
        Map.entry("grid/shaper/chebyshev.nitro",
            new Named("ef6a0bee3ff60a55ec6c37c32c1834a5726bed9568e16845e31afc754ff1d95c", Rule.CARRIER)),
        Map.entry("math/abs.nitro",
            new Named("3117f9bfb11104a4a11fa50660b9e66a82aee6c453b9528b942243030125229f", Rule.CARRIER)),
        Map.entry("phase/grid_phase_shift.nitro",
            new Named("b0660991a48cd547d92fce716be2e8630ab0b0441fabd21a1d5043086e4e280d", Rule.CARRIER)),
        Map.entry("grid/data/gate_stepper_setter.nitro",
            new Named("99b9945afdc3c4a3142ec0d1893a31c261a72fe1b91908731e92e26669cded6c", Rule.CARRIER)),
        Map.entry("grid/data/pitches_stepper_setter.nitro",
            new Named("996383f2bfb58e8f32503a4655cb0ed5c6cfb8f94b16ecc667e7e0f18c5a6cca", Rule.CARRIER)),
        Map.entry("grid/data/probabilities_stepper_setter.nitro",
            new Named("d44b5170c47983d25e8ee64ad262e2efebba0748692ac5a9303c8ec4704947b1", Rule.CARRIER)),
        Map.entry("grid/data/steps_stepper_setter.nitro",
            new Named("c463fe0d44613ac04ad7fd8034bf8ed055ddcf2b80c74d59260131d913b9cb1a", Rule.CARRIER)),
        Map.entry("grid/phase/accents_setter.nitro",
            new Named("c482978ac5f150d90dfb10642f39de778e6bb4b7c03ff3a254bd6181f1c37b49", Rule.CARRIER)),
        Map.entry("grid/pitch/note_mask_12.nitro",
            new Named("59f19609619b4958080cc57f8968ce1e29464d6c32db9ce7e667e05065e13453", Rule.CARRIER)),
        Map.entry("sampler/key_hash.nitro",
            new Named("58368da77d5eb850cad4886dd777a7fb436531cb23cf33511ea654214ba11b4e", Rule.CARRIER)),
        Map.entry("grid/pitch/grid_pitch_class_constant.nitro",
            new Named("96963a96a33a866672265dc859de61e0a84a000b039008d33e8f3d03ec498cad", Rule.CARRIER)),
        Map.entry("grid/pitch/grid_root_key.nitro",
            new Named("f035e6d46f8dac85a3da49ffe2ae1e5595ec445a8d2ddcc3a0f457ae948a07e6", Rule.CARRIER)),
        Map.entry("grid/midi/grid_key_on.nitro",
            new Named("137ab0cbe4a3630f678502ec7abc015707f721fd2371ca654a78d337bb5321f3", Rule.CARRIER)),
        Map.entry("grid/io/note_in_channel_check.nitro",
            new Named("374429fc9a6724ea01cf7a2b2c8bdf8993a511651798abdb17e0939040237a8f", Rule.CARRIER)),
        Map.entry("grid/mix/voice_stack_toggle.nitro",
            new Named("7faf5a2b45511cdb998adec5a38df5555ff9f3bc0b8a164ff1ed82f99dcdb04b", Rule.CARRIER)),
        Map.entry("lfo/sh_lfo/landom.nitro",
            new Named("7bc6e62579bfe74a36e145552b6bea7fc9a3e2a91a3e59d7c65acb2293c4636b", Rule.CARRIER)),
        variant("grid/io/audio_out.nitro", "fdb4b59c3836c4f29c6315767a818b88994fd5e8c274d3d02cf68f8f6cc6f952")
    );

    private static Map.Entry<String, Named> variant(String resource, String digest) {
        return Map.entry(resource, new Named(digest, Rule.TRANSFORM));
    }

    static Rule classify(vP2 source) {
        return switch (source.getClass().getName()) {
            case "plf" -> {
                String path = source.MgQ();
                Named named = path == null ? null : ARCHIVE.get(path);
                yield named != null && named.digest().equals(digest(source.BBg())) ? named.rule() : null;
            }
            case "bjh" -> {
                String hash = digest(source.BBg());
                if (hash == null) yield null;
                yield GridLegacyEmbedded.classify(hash);
            }
            default -> null;
        };
    }

    static boolean gridModulationFx(vP2 original) {
        String path = original.MgQ();
        return ("mod_fx/flanger_module.nitro".equals(path) || "mod_fx/phaser_module.nitro".equals(path))
            && classify(original) == Rule.TRANSFORM;
    }

    static String digest(byte[] payload) {
        if (payload == null) return null;
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(payload));
        } catch (NoSuchAlgorithmException error) {
            throw new IllegalStateException(error);
        }
    }
}
