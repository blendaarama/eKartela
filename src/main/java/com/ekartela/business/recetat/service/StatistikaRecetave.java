package com.ekartela.business.recetat.service;

// numra te pergjithshem per shendetin publik (pa te dhena personale)
public record StatistikaRecetave(long recetat, long paralajmerimeAlergji, long paralajmerimeNderveprim,
                                 long vendimeVazhdon, long vendimeNdryshon, long vendimeAnulon) { }
