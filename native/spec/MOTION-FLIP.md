# حركة التقليب المعتمدة — «الصفوف تتقلب على محورها»

**القرار:** أحمد اختار النموذج الأول من `minbar-list-flip2.mp4` (٢٧ ديسمبر ٢٠٢٦، ٤:٠٠ م). ده المرجع الوحيد المعتمد.
**ملف المرجع:** `reference/list-flip-model1.mp4` — ١٢ ثانية، 780×1688 (390×844 @2x)، 25 إطار/ثانية، ٣٠٠ إطار. الإطارات الخام في `frames_lf/` (f00000…f00299).
**صفحة النموذج:** `sample-listflip.html` (باراميتر `?static=1` يوقف الحركة للمقارنة بالتصميم).
**مطبَّقة في التطبيق:** `sample-remaining.html` — الدالة `window.listFlip()` على `#rowsList`.

## الفكرة
الصفوف بتتقلب على محورها الأفقي (rotateX) حسب بُعدها عن وسط منطقة القايمة، وهي بتنزل بالسكرول. مش حركة تشغيل بمؤقّت: الحركة مربوطة بموضع السكرول، فسرعة التقليب = سرعة إصبع المستخدم.

## المعادلة (بالظبط زي النموذج)
لكل صف:

```
p = (مركز الصف − مركز القايمة) / (نصف ارتفاع القايمة)     // من -1 (فوق) لـ +1 (تحت)
transform-origin: 50% 50%
transform: perspective(1000px) rotateX(p * 26deg) scale(1 − |p| * 0.09)
opacity:   1 − |p| * 0.30
```

لو |p| > 1.6 → يتشال الـ transform (الصف برّه الشاشة أصلاً، توفير رسم).

## القيم المرجعية
| العنصر | القيمة |
| --- | --- |
| زاوية التقليب القصوى | ٢٦° عند الحرف (p = ±1) |
| perspective | 1000px (جوه الـ transform نفسه) |
| transform-origin | 50% 50% (مركز الصف) |
| التقليص | scale من 1 عند النص لـ 0.91 عند الحرف |
| التلاشي | opacity من 1 عند النص لـ 0.70 عند الحرف |
| duration / easing | مفيش — ربط مباشر بالسكرول، بدون CSS transition |
| stagger | مفيش — الإزاحة بين الصفوف ناتجة عن موضعها مش عن ترتيبها |
| سرعة السكرول في النموذج | 132px/ثانية، خطية (عشان تبان الحركة في الفيديو) |
| ارتفاع الصف | 73px + فاصل 9px = pitch 82px (نفس التصميم المعتمد t4.50) |
| منطقة القايمة | top: 152px، bottom: 22px (CSS)، وماسك تلاشي 22px فوق و20px تحت |
| تحديث | `requestAnimationFrame` واحد لكل حدث سكرول، listener بـ `passive:true` |

## طريقة التركيب في أي شاشة تانية
1. الحاوية (اللي فيها الصفوف) تاخد `overflow-y:auto` و `perspective:1000px`.
2. الصفوف تاخد `will-change:transform,opacity`.
3. حط السكربت ده وغيّر `rowsList` لـ id الحاوية:

```js
(function(){
  const wrap=document.getElementById('rowsList'); if(!wrap) return;
  const K=26, SC=0.09, OP=0.30;
  let raf=null;
  function apply(){
    raf=null;
    const mid=wrap.clientHeight/2;
    const rows=wrap.children;
    for(let i=0;i<rows.length;i++){
      const r=rows[i];
      const y=r.offsetTop+r.offsetHeight/2-wrap.scrollTop;
      const p=(y-mid)/mid;
      if(Math.abs(p)>1.6){r.style.transform='';continue;}
      const ap=Math.abs(p);
      r.style.transformOrigin='50% 50%';
      r.style.transform='rotateX('+(p*K).toFixed(2)+'deg) scale('+(1-ap*SC).toFixed(3)+')';
      r.style.opacity=(1-ap*OP).toFixed(3);
    }
  }
  wrap.addEventListener('scroll', ()=>{ if(!raf) raf=requestAnimationFrame(apply); }, {passive:true});
  window.addEventListener('resize', ()=>{ if(!raf) raf=requestAnimationFrame(apply); });
  window.listFlip=apply;
})();
```

**تحذير مهم:** استخدم `offsetTop` و `scrollTop` مش `getBoundingClientRect` — لأن الـ rect بيتأثر بالـ transform نفسه فيعمل حلقة تغذية راجعة ويرجّع الحركة غلط.

## النماذج المرفوضة (للأرشيف)
- نموذج ٢: `rotateY(p * -42deg) translateX(p * -15px)` — لفّ جانبي. مرفوض.
- نموذج ٣: `rotateX(-62 * p)` بـ transform-origin فوق/تحت حسب الجهة — تقليب صفحات. مرفوض.
الاتنين موجودين في `sample-listflip.html` (الشروط `m===2` و `m===3`) لو احتاجنا نرجع لهم.

## ملاحظة على انتقال الشاشات (٤:٠٣ م)
قرار أحمد: **مفيش حركة انتقال جديدة**. الانتقال بين «ابدأ» والشاشة اللي بعدها موجود في عيّنة `minbar-transitions-web` وهي المرجع، ومفيش في الملف ده أي قسم Screen transition عن قصد. الحركة هنا للقايمة بس (سكرول).

## صور المشايخ في دواير القايمة (٤:٠٣ م)
- `#vList .av.hasimg` — نفس الـ 42px ونفس الظل، `overflow:hidden` و `padding:0` و خلفية `#0f241d`.
- `#vList .av.hasimg img` — `width/height:100%`, `object-fit:cover`, `object-position:50% 18%`, `border-radius:50%`.
- fallback: لو الصورة فشلت (`error`) الدايرة بترجع `<div class="av">حرف</div>`.
- بيانات المشايخ في `sample-remaining.html` بقى فيها حقل `img` لكل شيخ (`null` لحسان).
