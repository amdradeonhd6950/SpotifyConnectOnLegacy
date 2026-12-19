// Assemble Thumb-2 with -DSITE=80106 -DEND_OFFSET=0x1b2ec (loader)
// or -DSITE=666548 -DEND_OFFSET=0x10c908 (libc). See Arm32StatCompat.
// ip selects fstatat64(fd,path,buf,flags) or fstat64(fd,buf).
.syntax unified
.thumb
.text
.org SITE
bl helper
.org END_OFFSET
.thumb_func
helper:
movw ip, #327
cmp.w r3, #4096
bne done
cmp r0, #0
blt done
ldrb.w ip, [r1]
cmp.w ip, #0
movw ip, #327
bne done
mov r1, r2
movw ip, #197
done:
bx lr
